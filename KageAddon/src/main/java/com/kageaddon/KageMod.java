package com.kageaddon;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(KageMod.ID)
public class KageMod {
    public static final String ID = "kagekage";

    public KageMod(IEventBus bus) {
        ModContent.ITEMS.register(bus);
        ModContent.SOUNDS.register(bus);
        ModContent.ATTACHMENTS.register(bus);
        bus.addListener(Network::register);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) e.accept(ModContent.FRUIT.get());
        });
        if (FMLEnvironment.dist == Dist.CLIENT) KageClient.init(bus);
    }
}
