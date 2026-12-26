package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.item.BeachBallItem;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegisters {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AquaticWorld.MODID);

    public static final DeferredItem<SpawnEggItem> SEAL_SPAWN_EGG = ITEMS.registerItem("seal_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SEAL.get())));
    public static final DeferredItem<Item> RUBBER_BALL = ITEMS.registerItem("rubber_ball", Item::new);
    public static final DeferredItem<BeachBallItem> BEACH_BALL = ITEMS.registerItem("beach_ball", properties -> new BeachBallItem(properties, DyeColor.RED, DyeColor.WHITE));
    public static final DeferredItem<Item> SULFUR_CRYSTAL = ITEMS.registerItem("sulfur_crystal", Item::new);
    public static final DeferredItem<SpawnEggItem> SULFUR_VENT_CRAB_SPAWN_EGG = ITEMS.registerItem("sulfur_vent_crab_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SULFUR_VENT_CRAB.get())));
    public static final DeferredItem<Item> SULFUROUS_CHITIN = ITEMS.registerItem("sulfurous_chitin", Item::new);

    public static final DeferredItem<BlockItem> VENT_MOUTH = ITEMS.registerSimpleBlockItem(BlockRegisters.VENT_MOUTH);
    public static final DeferredItem<BlockItem> SULFUR_DEPOSIT = ITEMS.registerSimpleBlockItem(BlockRegisters.SULFUR_DEPOSIT);
    public static final DeferredItem<BlockItem> MICROBIAL_MAT = ITEMS.registerSimpleBlockItem(BlockRegisters.MICROBIAL_MAT);

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEAL_SPAWN_EGG);
            event.accept(SULFUR_VENT_CRAB_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(RUBBER_BALL);
            event.accept(BEACH_BALL);
        }
        if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(VENT_MOUTH);
            event.accept(SULFUR_DEPOSIT);
            event.accept(MICROBIAL_MAT);
        }
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(SULFUR_CRYSTAL);
            event.accept(SULFUROUS_CHITIN);
        }
    }
}
