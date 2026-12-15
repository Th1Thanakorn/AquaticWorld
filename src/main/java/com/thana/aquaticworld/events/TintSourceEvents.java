package com.thana.aquaticworld.events;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.item.model.BeachBallTintSource;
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
