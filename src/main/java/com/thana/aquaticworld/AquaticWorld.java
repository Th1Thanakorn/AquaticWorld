package com.thana.aquaticworld;

import com.thana.aquaticworld.entity.EntityRegisters;
import com.thana.aquaticworld.item.ItemRegisters;
import com.thana.aquaticworld.sound.SoundRegisters;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(AquaticWorld.MODID)
public class AquaticWorld {

    public static final String MODID = "aquaticworld";

    public AquaticWorld(IEventBus eventBus, ModContainer container) {
        eventBus.addListener(this::commonSetup);

        EntityRegisters.ENTITY_TYPES.register(eventBus);
        ItemRegisters.ITEMS.register(eventBus);
        SoundRegisters.SOUND_EVENTS.register(eventBus);

        eventBus.addListener(EntityRegisters::registerAttributes);
        eventBus.addListener(ItemRegisters::addCreative);

        NeoForge.EVENT_BUS.register(this);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
