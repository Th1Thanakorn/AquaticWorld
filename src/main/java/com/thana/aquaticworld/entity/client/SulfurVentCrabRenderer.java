package com.thana.aquaticworld.entity.client;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.SulfurVentCrab;
import com.thana.aquaticworld.entity.client.model.SulfurVentCrabModel;
import com.thana.aquaticworld.entity.client.state.SulfurVentCrabRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SulfurVentCrabRenderer extends MobRenderer<SulfurVentCrab, SulfurVentCrabRenderState, SulfurVentCrabModel> {

    private static final Identifier TEXTURES = Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "textures/entity/sulfur_vent_crab.png");

    public SulfurVentCrabRenderer(EntityRendererProvider.Context context) {
        super(context, new SulfurVentCrabModel(context.bakeLayer(SulfurVentCrabModel.LAYER)), 0.25F);
    }

    @Override
    public void extractRenderState(SulfurVentCrab entity, SulfurVentCrabRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);

        float turnDelta = Mth.wrapDegrees(entity.yBodyRot - entity.yBodyRotO);

        state.attacking = entity.isAttackAnimating();
        state.isResting = entity.isResting();
        state.swimmingBlend = entity.getSwimmingBlend(partialTicks);
        state.restingBlend = entity.getRestingBlend(partialTicks);
        state.attackProgress = state.attacking ? entity.getAttackAnimationProgress(partialTicks) : 0.0f;
        state.turnAmount = Mth.clamp(turnDelta / 20.0f, -1.0f, 1.0f);
        state.hurtProgress = entity.hurtTime > 0 ? Mth.clamp((entity.hurtTime - partialTicks) / Math.max(1.0f, entity.hurtDuration), 0.0f, 1.0f) : 0.0f;
    }

    @Override
    public SulfurVentCrabRenderState createRenderState() {
        return new SulfurVentCrabRenderState();
    }

    @Override
    public Identifier getTextureLocation(SulfurVentCrabRenderState state) {
        return TEXTURES;
    }
}
