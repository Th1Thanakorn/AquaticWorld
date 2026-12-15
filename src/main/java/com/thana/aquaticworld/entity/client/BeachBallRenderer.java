package com.thana.aquaticworld.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.BeachBall;
import com.thana.aquaticworld.entity.client.model.BeachBallModel;
import com.thana.aquaticworld.entity.client.state.BeachBallRenderState;
import com.thana.aquaticworld.utils.ColorHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.NeoForgeMod;

public class BeachBallRenderer extends EntityRenderer<BeachBall, BeachBallRenderState> {

    private static final Identifier TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/beach_ball.png");

    private final BeachBallModel model;

    public BeachBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new BeachBallModel(context.bakeLayer(BeachBallModel.LAYER));
        this.shadowRadius = 0.25f;
    }

    @Override
    public BeachBallRenderState createRenderState() {
        return new BeachBallRenderState();
    }

    @Override
    public void extractRenderState(BeachBall entity, BeachBallRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        state.primaryColor = ColorHelper.textureARGB(entity.getPrimaryColor());
        state.secondaryColor = ColorHelper.textureARGB(entity.getSecondaryColor());

        boolean inWater = entity.getFluidHeight(NeoForgeMod.WATER_TYPE.value()) > 0.0;

        state.xRot = inWater ? 0.0f : entity.getXRot(partialTicks);
        state.yRot = inWater ? 0.0f : entity.getYRot(partialTicks);

        state.spin = entity.getSpinAngle();
    }

    @Override
    public void submit(BeachBallRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        model.setupAnim(state);
        poseStack.pushPose();
        model.getBody().translateAndRotate(poseStack);

        // Base
        collector.order(-1).submitModelPart(model.getBase(), poseStack, RenderTypes.entityCutout(TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xffffffff, state.outlineColor);

        // Primary
        collector.order(0).submitModelPart(model.getPrimary(), poseStack, RenderTypes.entityCutout(TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, state.primaryColor, state.outlineColor);

        // Secondary
        collector.order(0).submitModelPart(model.getSecondary(), poseStack, RenderTypes.entityCutout(TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, state.secondaryColor, state.outlineColor);
        poseStack.popPose();
    }
}
