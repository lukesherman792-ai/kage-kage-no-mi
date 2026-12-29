package com.kageaddon;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModContent {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, KageMod.ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, KageMod.ID);
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, KageMod.ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> EAT_SOUND = SOUNDS.register("fruit.eat",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(KageMod.ID, "fruit.eat")));

    public static final DeferredHolder<Item, KageFruitItem> FRUIT = ITEMS.register("kage_kage_no_mi",
            () -> new KageFruitItem(new Item.Properties().stacksTo(1).fireResistant()
                    .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).alwaysEdible().build())));

    /** Saved with the player and kept after death. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> HAS_KAGE =
            ATTACHMENTS.register("has_kage",
                    () -> AttachmentType.builder(() -> false).serialize(Codec.BOOL).copyOnDeath().build());

    private ModContent() {}
}
