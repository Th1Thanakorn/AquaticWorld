package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.item.BeachBallItem;
import com.thana.aquaticworld.utils.ItemAttributeHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegisters {

    public static final ItemAttributeHelper ATTRIBUTES = new ItemAttributeHelper(AquaticWorld.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AquaticWorld.MODID);

    private static final ResourceKey<EquipmentAsset> CHITIN_FINS_ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "chitin_fins"));

    public static final DeferredItem<SpawnEggItem> SEAL_SPAWN_EGG = ITEMS.registerItem("seal_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SEAL.get())));
    public static final DeferredItem<Item> RUBBER_BALL = ITEMS.registerItem("rubber_ball", Item::new);
    public static final DeferredItem<BeachBallItem> BEACH_BALL = ITEMS.registerItem("beach_ball", properties -> new BeachBallItem(properties, DyeColor.RED, DyeColor.WHITE));
    public static final DeferredItem<Item> SULFUR_CRYSTAL = ITEMS.registerItem("sulfur_crystal", Item::new);
    public static final DeferredItem<SpawnEggItem> SULFUR_VENT_CRAB_SPAWN_EGG = ITEMS.registerItem("sulfur_vent_crab_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SULFUR_VENT_CRAB.get())));
    public static final DeferredItem<Item> SULFUROUS_CHITIN = ITEMS.registerItem("sulfurous_chitin", Item::new);
    public static final DeferredItem<Item> CHITIN_PLATE = ITEMS.registerItem("chitin_plate", Item::new);
    public static final DeferredItem<Item> CHITIN_FINS = ITEMS.registerItem("chitin_fins", properties -> new Item(properties.stacksTo(1).equippable(EquipmentSlot.FEET).attributes(ATTRIBUTES.addSingleton(Attributes.WATER_MOVEMENT_EFFICIENCY, "chitin_fins_water_movement", 0.8D, EquipmentSlotGroup.FEET)).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.FEET).setAsset(CHITIN_FINS_ASSET).build()).repairable(CHITIN_PLATE.get())));

    public static final DeferredItem<BlockItem> VENT_MOUTH = ITEMS.registerSimpleBlockItem(BlockRegisters.VENT_MOUTH);
    public static final DeferredItem<BlockItem> SULFUR_DEPOSIT = ITEMS.registerSimpleBlockItem(BlockRegisters.SULFUR_DEPOSIT);
    public static final DeferredItem<BlockItem> MICROBIAL_MAT = ITEMS.registerSimpleBlockItem(BlockRegisters.MICROBIAL_MAT);
    public static final DeferredItem<BlockItem> CHITIN_BLOCK = ITEMS.registerSimpleBlockItem(BlockRegisters.CHITIN_BLOCK);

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
            event.accept(CHITIN_PLATE);
            event.accept(CHITIN_BLOCK);
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(CHITIN_FINS);
        }
    }
}
