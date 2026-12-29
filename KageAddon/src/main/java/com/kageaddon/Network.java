package com.kageaddon;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Network {
    public record UseAbility(int ability) implements CustomPacketPayload {
        public static final Type<UseAbility> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(KageMod.ID, "use_ability"));
        public static final StreamCodec<ByteBuf, UseAbility> CODEC =
                ByteBufCodecs.VAR_INT.map(UseAbility::new, UseAbility::ability);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(UseAbility.TYPE, UseAbility.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) Abilities.use(player, payload.ability());
        });
    }

    private Network() {}
}
