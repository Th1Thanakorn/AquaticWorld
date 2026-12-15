package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.item.BeachBallItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegisters {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AquaticWorld.MODID);

    public static final DeferredItem<SpawnEggItem> SEAL_SPAWN_EGG = ITEMS.registerItem("seal_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SEAL.get())));
    public static final DeferredItem<Item> RUBBER_BALL = ITEMS.registerItem("rubber_ball", Item::new);
    public static final DeferredItem<BeachBallItem> BEACH_BALL = ITEMS.registerItem("beach_ball", properties -> new BeachBallItem(properties, DyeColor.RED, DyeColor.WHITE));

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEAL_SPAWN_EGG);
        }
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(RUBBER_BALL);
            event.accept(BEACH_BALL);
        }
    }
}
