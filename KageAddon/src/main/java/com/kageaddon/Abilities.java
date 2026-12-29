package com.kageaddon;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** All ability logic runs on the server. */
public final class Abilities {
    private static final int[] COOLDOWN = {100, 80, 200};
    private static final Map<UUID, long[]> READY_AT = new HashMap<>();

    public static void use(ServerPlayer player, int id) {
        if (id < 0 || id >= COOLDOWN.length || !player.isAlive() || player.isSpectator()) return;
        if (!player.getData(ModContent.HAS_KAGE)) return;

        ServerLevel level = player.serverLevel();
        long now = level.getServer().getTickCount();
        long[] ready = READY_AT.computeIfAbsent(player.getUUID(), k -> new long[COOLDOWN.length]);
        // a stored time far in the future is left over from an earlier world
        if (now < ready[id] && ready[id] - now <= COOLDOWN[id]) {
            long seconds = (ready[id] - now + 19) / 20;
            player.displayClientMessage(Component.translatable("message.kagekage.cooldown", seconds), true);
            return;
        }

        boolean used = switch (id) {
            case 0 -> spikes(level, player);
            case 1 -> step(level, player);
            default -> bind(level, player);
        };
        if (used) ready[id] = now + COOLDOWN[id];
    }

    private static boolean spikes(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1.0E-4) return false;
        flat = flat.normalize();
        for (int i = 2; i <= 9; i++) {
            Vec3 at = player.position().add(flat.scale(i));
            for (int h = 0; h < 8; h++) {
                level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + h * 0.25, at.z,
                        2, 0.15 * (1 - h / 8.0), 0.05, 0.15 * (1 - h / 8.0), 0);
            }
            for (LivingEntity target : targets(level, player, new AABB(at, at).inflate(1.0, 1.5, 1.0))) {
                if (target.hurt(level.damageSources().indirectMagic(player, player), 8.0F)) {
                    target.setDeltaMovement(target.getDeltaMovement().add(0, 0.6, 0));
                    target.hurtMarked = true;
                }
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.PLAYERS, 1.0F, 0.7F);
        return true;
    }

    private static boolean step(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 start = player.position();
        double reach = 0;
        // walk forward and stop at the first obstacle, so it cannot pass through walls
        for (double d = 0.5; d <= 12; d += 0.5) {
            if (!level.noCollision(player, player.getBoundingBox().move(look.scale(d)))) break;
            reach = d;
        }
        if (reach < 1) return false;
        Vec3 end = start.add(look.scale(reach));
        burst(level, start);
        player.stopRiding();
        player.teleportTo(end.x, end.y, end.z);
        player.resetFallDistance();
        burst(level, end);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 0.6F);
        return true;
    }

    private static boolean bind(ServerLevel level, ServerPlayer player) {
        Vec3 centre = player.position().add(player.getLookAngle().scale(5));
        var found = targets(level, player, new AABB(centre, centre).inflate(4));
        found.removeIf(t -> !player.hasLineOfSight(t));
        if (found.isEmpty()) return false;
        for (LivingEntity target : found) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 6), player);
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1), player);
            for (int i = 0; i < 16; i++) {
                double angle = Math.PI * 2 * i / 16;
                level.sendParticles(ParticleTypes.WITCH, target.getX() + Math.cos(angle) * 0.7,
                        target.getY() + i * 0.08, target.getZ() + Math.sin(angle) * 0.7, 1, 0, 0, 0, 0);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0F, 0.5F);
        return true;
    }

    private static java.util.List<LivingEntity> targets(ServerLevel level, ServerPlayer player, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive() && !e.isAlliedTo(player));
    }

    private static void burst(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y + 1, at.z, 30, 0.3, 0.6, 0.3, 0.03);
    }

    private Abilities() {}
}
