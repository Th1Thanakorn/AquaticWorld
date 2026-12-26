package com.thana.aquaticworld.events;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.block.model.MicrobialMatTintSource;
import com.thana.aquaticworld.item.model.BeachBallTintSource;
import com.thana.aquaticworld.registers.BlockRegisters;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.List;

@EventBusSubscriber(modid = AquaticWorld.MODID, value = Dist.CLIENT)
public class TintSourceEvents {

    @SubscribeEvent
    public static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "beach_ball_color"), BeachBallTintSource.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerBlockTintSources(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new MicrobialMatTintSource()), BlockRegisters.MICROBIAL_MAT.get());
    }
}
