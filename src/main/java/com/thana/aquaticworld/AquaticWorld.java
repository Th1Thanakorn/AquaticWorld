package com.thana.aquaticworld;

import com.thana.aquaticworld.registers.*;
import com.thana.aquaticworld.worldgen.HydrothermalVentRegion;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import terrablender.api.Regions;

@Mod(AquaticWorld.MODID)
public class AquaticWorld {

    public static final String MODID = "aquaticworld";

    public AquaticWorld(IEventBus eventBus, ModContainer container) {
        eventBus.addListener(this::commonSetup);

        EntityRegisters.ENTITY_TYPES.register(eventBus);
        BlockRegisters.BLOCKS.register(eventBus);
        ItemRegisters.ITEMS.register(eventBus);
        SoundRegisters.SOUND_EVENTS.register(eventBus);
        DataComponentRegisters.DATA_COMPONENTS.register(eventBus);
        RecipeRegisters.RECIPE_SERIALIZERS.register(eventBus);
        BrainRegisters.MEMORY_MODULES.register(eventBus);
        BrainRegisters.SENSOR_TYPES.register(eventBus);
        WorldGenRegisters.FEATURE_TYPES.register(eventBus);

        eventBus.addListener(EntityRegisters::registerAttributes);
        eventBus.addListener(ItemRegisters::addCreative);

        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Regions.register(new HydrothermalVentRegion());
        });
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
