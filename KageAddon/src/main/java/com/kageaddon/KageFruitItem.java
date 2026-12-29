package com.kageaddon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KageFruitItem extends Item {
    public KageFruitItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 44;
    }

    @Override
    public SoundEvent getEatingSound() {
        return ModContent.EAT_SOUND.get();
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level instanceof ServerLevel server && remaining % 4 == 0) {
            server.sendParticles(ParticleTypes.WITCH, entity.getX(), entity.getEyeY() - 0.3, entity.getZ(),
                    6, 0.3, 0.2, 0.3, 0.02);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (level instanceof ServerLevel server && entity instanceof ServerPlayer player) {
            player.setData(ModContent.HAS_KAGE, true);
            // expanding rings of shadow
            for (int ring = 1; ring <= 4; ring++) {
                for (int i = 0; i < 24; i++) {
                    double angle = Math.PI * 2 * i / 24;
                    server.sendParticles(ParticleTypes.SQUID_INK,
                            player.getX() + Math.cos(angle) * ring, player.getY() + 0.1,
                            player.getZ() + Math.sin(angle) * ring, 1, 0, 0, 0, 0);
                }
            }
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(),
                    200, 0.5, 1.0, 0.5, 0.1);
            server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_CHARGE,
                    SoundSource.PLAYERS, 1.0F, 0.6F);
            player.displayClientMessage(
                    Component.translatable("message.kagekage.awaken", "G", "H", "J"), false);
        }
        return result;
    }
}
