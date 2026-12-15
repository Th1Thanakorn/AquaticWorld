package com.thana.aquaticworld.item.model;

import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(modid = AquaticWorld.MODID, value = Dist.CLIENT)
public class TintSourceEvents {

    @SubscribeEvent
    public static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "beach_ball_color"), BeachBallTintSource.MAP_CODEC);
    }
}
