package com.thana.aquaticworld.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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

public class BeachBallRenderer extends EntityRenderer<BeachBall, BeachBallRenderState> {

    private static final Identifier BASE_TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/beach_ball_base.png");
    private static final Identifier PRIMARY_COLOR_TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/beach_ball_primary_color.png");
    private static final Identifier SECONDARY_COLOR_TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/beach_ball_secondary_color.png");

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

        state.xRot = entity.getXRot(partialTicks);
        state.yRot = entity.getYRot(partialTicks);

        state.spin = entity.getSpinAngle();
    }

    @Override
    public void submit(BeachBallRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, poseStack, collector, camera);
        model.setupAnim(state);
        poseStack.pushPose();

        model.getBody().translateAndRotate(poseStack);

        // Base
        collector.order(-1).submitModelPart(model.getBase(), poseStack, RenderTypes.entityCutout(BASE_TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, 0xffffffff, state.outlineColor);

        // primary
        collector.order(0).submitModelPart(model.getPrimary(), poseStack, RenderTypes.entityCutout(PRIMARY_COLOR_TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, state.primaryColor, state.outlineColor);

        // secondary
        collector.order(0).submitModelPart(model.getSecondary(), poseStack, RenderTypes.entityCutout(SECONDARY_COLOR_TEXTURES), state.lightCoords, OverlayTexture.NO_OVERLAY, null, state.secondaryColor, state.outlineColor);
        poseStack.popPose();
    }
}
