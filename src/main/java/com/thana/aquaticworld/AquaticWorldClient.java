package com.thana.aquaticworld;

import com.thana.aquaticworld.entity.client.BeachBallRenderer;
import com.thana.aquaticworld.entity.client.SealRenderer;
import com.thana.aquaticworld.entity.client.SulfurVentCrabRenderer;
import com.thana.aquaticworld.entity.client.model.BeachBallModel;
import com.thana.aquaticworld.entity.client.model.SealModel;
import com.thana.aquaticworld.entity.client.model.SulfurVentCrabModel;
import com.thana.aquaticworld.registers.EntityRegisters;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = AquaticWorld.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AquaticWorld.MODID, value = Dist.CLIENT)
public class AquaticWorldClient {

    public AquaticWorldClient(ModContainer container) {
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SealModel.LAYER, SealModel::createBodyLayer);
        event.registerLayerDefinition(BeachBallModel.LAYER, BeachBallModel::createBodyLayer);
        event.registerLayerDefinition(SulfurVentCrabModel.LAYER, SulfurVentCrabModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegisters.SEAL.get(), SealRenderer::new);
        event.registerEntityRenderer(EntityRegisters.BEACH_BALL.get(), BeachBallRenderer::new);
        event.registerEntityRenderer(EntityRegisters.SULFUR_VENT_CRAB.get(), SulfurVentCrabRenderer::new);
    }
}
