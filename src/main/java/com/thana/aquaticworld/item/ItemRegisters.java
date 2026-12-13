package com.thana.aquaticworld.item;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.EntityRegisters;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemRegisters {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AquaticWorld.MODID);

    public static final DeferredItem<SpawnEggItem> SEAL_SPAWN_EGG = ITEMS.registerItem("seal_spawn_egg", properties -> new SpawnEggItem(properties.spawnEgg(EntityRegisters.SEAL.get())));

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(SEAL_SPAWN_EGG);
        }
    }
}
