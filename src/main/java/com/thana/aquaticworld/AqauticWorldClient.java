package com.thana.aquaticworld;

import com.thana.aquaticworld.registers.EntityRegisters;
import com.thana.aquaticworld.entity.client.SealRenderer;
import com.thana.aquaticworld.entity.model.SealModel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = AquaticWorld.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = AquaticWorld.MODID, value = Dist.CLIENT)
public class AqauticWorldClient {

    public AqauticWorldClient(ModContainer container) {
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SealModel.LAYER, SealModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegisters.SEAL.get(), SealRenderer::new);
    }
}
