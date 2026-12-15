package com.thana.aquaticworld.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.Seal;
import com.thana.aquaticworld.entity.client.state.SealRenderState;
import com.thana.aquaticworld.entity.client.model.SealModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class SealRenderer extends MobRenderer<Seal, SealRenderState, SealModel> {

    private static final Identifier WHITE_SEAL_TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/white_seal.png");
    private static final Identifier BLACK_SEAL_TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/black_seal.png");

    public SealRenderer(EntityRendererProvider.Context context) {
        super(context, new SealModel(context.bakeLayer(SealModel.LAYER)), 0.35f);
    }

    @Override
    protected void scale(SealRenderState state, PoseStack poseStack) {
        super.scale(state, poseStack);
        if (state.isBaby) {
            poseStack.scale(0.5f, 0.5f, 0.5f);
        }
    }

    @Override
    public void extractRenderState(Seal entity, SealRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.variant = entity.getVariant();
    }

    @Override
    public Identifier getTextureLocation(SealRenderState state) {
        return switch (state.variant) {
            case WHITE -> WHITE_SEAL_TEXTURES;
            case BLACK -> BLACK_SEAL_TEXTURES;
        };
    }

    @Override
    public SealRenderState createRenderState() {
        return new SealRenderState();
    }
}
