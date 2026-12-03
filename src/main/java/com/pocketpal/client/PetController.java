package com.pocketpal.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * Spawns the pet as a client-only entity and steers it every tick.
 * It uses a negative entity id, which the server never hands out,
 * so it can never clash with a real mob.
 */
final class PetController {
    private PetController() {}

    private static final int PET_ID = -424242;

    private static Entity pet;
    private static ClientLevel petLevel;
    private static PetType petType;
    private static boolean needsRespawn = true;
    private static int ticks = 0;

    static void respawn() {
        needsRespawn = true;
    }

    static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        PalConfig cfg = PalConfig.get();

        if (level == null || player == null) {
            pet = null;
            petLevel = null;
            return;
        }

        // New world, new dimension, or the pet got removed: start over.
        if (pet != null && (petLevel != level || pet.isRemoved())) {
            pet = null;
        }

        if (needsRespawn || pet == null) {
            remove(level);
            needsRespawn = false;
            if (cfg.visible && !player.isSpectator()) {
                spawn(level, player, cfg);
            }
        }
        if (pet == null) return;

        ticks++;
        follow(level, player);

        if (cfg.particles) {
            if (ticks % 40 == 0) {
                level.addParticle(ParticleTypes.END_ROD,
                        pet.getX(), pet.getY() + pet.getBbHeight() + 0.2, pet.getZ(), 0, 0.02, 0);
            }
            // Hearts when you crouch right next to your pal.
            if (player.isShiftKeyDown() && player.distanceTo(pet) < 2.5 && ticks % 8 == 0) {
                level.addParticle(ParticleTypes.HEART,
                        pet.getX(), pet.getY() + pet.getBbHeight() + 0.3, pet.getZ(), 0, 0.05, 0);
            }
        }
    }

    private static void spawn(ClientLevel level, LocalPlayer player, PalConfig cfg) {
        petType = PetType.fromName(cfg.pet);
        EntityType<?> type = petType.type();
        if (type == null) return;
        Entity e = type.create(level, EntitySpawnReason.LOAD);
        if (e == null) return;

        e.setId(PET_ID);
        PetSkins.apply(e, petType, level);
        e.setNoGravity(true);
        e.setSilent(!cfg.sounds);
        e.setInvulnerable(true);
        if (e instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        if (cfg.baby && e instanceof AgeableMob ageable) {
            ageable.setBaby(true);
        }
        if (cfg.name != null && !cfg.name.isBlank()) {
            e.setCustomName(Component.literal(cfg.name));
            e.setCustomNameVisible(true);
        }

        double[] target = targetPos(level, player, 0);
        e.setPos(target[0], target[1], target[2]);
        e.setYRot(player.getYRot());

        level.addEntity(e);
        pet = e;
        petLevel = level;
    }

    private static void remove(ClientLevel level) {
        if (pet != null) {
            level.removeEntity(pet.getId(), Entity.RemovalReason.DISCARDED);
        }
        pet = null;
    }

    /** Where the pet wants to be: just behind you and off to the side. */
    private static double[] targetPos(ClientLevel level, LocalPlayer player, int t) {
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;
        double fx = -Mth.sin(yaw);
        double fz = Mth.cos(yaw);
        // Right-hand side vector.
        double rx = -fz;
        double rz = fx;

        boolean flying = petType != null && petType.flying;
        double back = flying ? 0.6 : 1.4;
        double side = flying ? 0.8 : 1.1;
        double x = player.getX() - fx * back + rx * side;
        double z = player.getZ() - fz * back + rz * side;
        double y;
        if (flying) {
            y = player.getY() + 1.5 + Math.sin((ticks + t) * 0.12) * 0.12;
        } else {
            y = groundY(level, x, player.getY(), z);
        }
        return new double[]{x, y, z};
    }

    /** Find the floor under a spot so walking pets don't float. */
    private static double groundY(ClientLevel level, double x, double startY, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int top = Mth.floor(startY) + 1;
        for (int y = top; y > top - 6; y--) {
            pos.set(bx, y - 1, bz);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                pos.set(bx, y, bz);
                if (level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                    return y;
                }
            }
        }
        return startY;
    }

    private static void follow(ClientLevel level, LocalPlayer player) {
        double[] target = targetPos(level, player, 0);
        double dx = target[0] - pet.getX();
        double dy = target[1] - pet.getY();
        double dz = target[2] - pet.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        double nx;
        double ny;
        double nz;
        if (dist > 16) {
            // Too far (teleport, fast travel): pop right next to you.
            nx = target[0];
            ny = target[1];
            nz = target[2];
        } else {
            double speed = dist > 4 ? 0.35 : 0.2;
            nx = pet.getX() + dx * speed;
            ny = pet.getY() + dy * 0.3;
            nz = pet.getZ() + dz * speed;
        }
        pet.setPos(nx, ny, nz);

        // Face where it's going, or look at you when standing still.
        double mx = nx - pet.xo;
        double mz = nz - pet.zo;
        float yaw;
        if (mx * mx + mz * mz > 0.0004) {
            yaw = (float) (Mth.atan2(mz, mx) * Mth.RAD_TO_DEG) - 90.0F;
        } else {
            double lx = player.getX() - nx;
            double lz = player.getZ() - nz;
            yaw = (float) (Mth.atan2(lz, lx) * Mth.RAD_TO_DEG) - 90.0F;
        }
        pet.setYRot(yaw);
        if (pet instanceof LivingEntity living) {
            living.setYHeadRot(yaw);
            living.setYBodyRot(yaw);
        }
    }
}
