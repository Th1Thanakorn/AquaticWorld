package com.thana.aquaticworld.entity.client;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.SulfurVentCrab;
import com.thana.aquaticworld.entity.client.model.SulfurVentCrabModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class SulfurVentCrabRenderer extends MobRenderer<SulfurVentCrab, LivingEntityRenderState, SulfurVentCrabModel> {

    private static final Identifier TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/sulfur_vent_crab.png");

    public SulfurVentCrabRenderer(EntityRendererProvider.Context context) {
        super(context, new SulfurVentCrabModel(context.bakeLayer(SulfurVentCrabModel.LAYER)), 0.25F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        return TEXTURES;
    }
}
