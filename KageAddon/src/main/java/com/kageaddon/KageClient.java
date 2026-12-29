package com.kageaddon;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Only loaded on the client. */
public final class KageClient {
    private static final KeyMapping[] KEYS = {
            key("spikes", GLFW.GLFW_KEY_G),
            key("step", GLFW.GLFW_KEY_H),
            key("bind", GLFW.GLFW_KEY_J)
    };

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.kagekage." + name, InputConstants.Type.KEYSYM, code, "key.categories.kagekage");
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            for (KeyMapping k : KEYS) e.register(k);
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            if (Minecraft.getInstance().player == null) return;
            for (int i = 0; i < KEYS.length; i++) {
                while (KEYS[i].consumeClick()) PacketDistributor.sendToServer(new Network.UseAbility(i));
            }
        });
    }

    private KageClient() {}
}
