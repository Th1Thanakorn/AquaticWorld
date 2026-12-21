package com.thana.aquaticworld.entity.client.model;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.client.state.SulfurVentCrabRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class SulfurVentCrabModel extends EntityModel<SulfurVentCrabRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "sulfur_vent_crab"), "main");

    private final ModelPart body;
    private final ModelPart rightClaw;
    private final ModelPart arm1;
    private final ModelPart claw1;
    private final ModelPart top1;
    private final ModelPart below1;
    private final ModelPart leftClaw;
    private final ModelPart arm2;
    private final ModelPart claw2;
    private final ModelPart top2;
    private final ModelPart below2;
    private final ModelPart leftleg1;
    private final ModelPart a1;
    private final ModelPart b1;
    private final ModelPart leftleg2;
    private final ModelPart a2;
    private final ModelPart b2;
    private final ModelPart leftleg3;
    private final ModelPart a3;
    private final ModelPart b3;
    private final ModelPart leftleg4;
    private final ModelPart a4;
    private final ModelPart b4;
    private final ModelPart rightleg1;
    private final ModelPart a5;
    private final ModelPart b5;
    private final ModelPart rightleg2;
    private final ModelPart a6;
    private final ModelPart b6;
    private final ModelPart rightleg3;
    private final ModelPart a7;
    private final ModelPart b7;
    private final ModelPart rightleg4;
    private final ModelPart a8;
    private final ModelPart b8;

    private final float bodyDefaultY;
    private final float bodyDefaultXRot;
    private final float bodyDefaultZRot;

    public SulfurVentCrabModel(ModelPart root) {
        super(root);
        this.body = root.getChild("body");
        this.bodyDefaultY = this.body.y;
        this.rightClaw = this.body.getChild("rightClaw");
        this.arm1 = this.rightClaw.getChild("arm1");
        this.claw1 = this.rightClaw.getChild("claw1");
        this.top1 = this.claw1.getChild("top1");
        this.below1 = this.claw1.getChild("below1");
        this.leftClaw = this.body.getChild("leftClaw");
        this.arm2 = this.leftClaw.getChild("arm2");
        this.claw2 = this.leftClaw.getChild("claw2");
        this.top2 = this.claw2.getChild("top2");
        this.below2 = this.claw2.getChild("below2");
        this.leftleg1 = this.body.getChild("leftleg1");
        this.a1 = this.leftleg1.getChild("a1");
        this.b1 = this.a1.getChild("b1");
        this.leftleg2 = this.body.getChild("leftleg2");
        this.a2 = this.leftleg2.getChild("a2");
        this.b2 = this.a2.getChild("b2");
        this.leftleg3 = this.body.getChild("leftleg3");
        this.a3 = this.leftleg3.getChild("a3");
        this.b3 = this.a3.getChild("b3");
        this.leftleg4 = this.body.getChild("leftleg4");
        this.a4 = this.leftleg4.getChild("a4");
        this.b4 = this.a4.getChild("b4");
        this.rightleg1 = this.body.getChild("rightleg1");
        this.a5 = this.rightleg1.getChild("a5");
        this.b5 = this.a5.getChild("b5");
        this.rightleg2 = this.body.getChild("rightleg2");
        this.a6 = this.rightleg2.getChild("a6");
        this.b6 = this.a6.getChild("b6");
        this.rightleg3 = this.body.getChild("rightleg3");
        this.a7 = this.rightleg3.getChild("a7");
        this.b7 = this.a7.getChild("b7");
        this.rightleg4 = this.body.getChild("rightleg4");
        this.a8 = this.rightleg4.getChild("a8");
        this.b8 = this.a8.getChild("b8");

        this.bodyDefaultXRot = this.body.xRot;
        this.bodyDefaultZRot = this.body.zRot;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.0F))
                .texOffs(6, 22).addBox(1.0F, -4.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                .texOffs(10, 22).addBox(-2.0F, -4.0F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 23.0F, 0.0F));

        PartDefinition rightClaw = body.addOrReplaceChild("rightClaw", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, -1.5F, -2.5F, 0.1309F, 0.1745F, 0.0F));

        PartDefinition arm1 = rightClaw.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(0, 19).addBox(-0.5F, -0.5F, -1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition claw1 = rightClaw.addOrReplaceChild("claw1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.5F, -1.5F, -0.1309F, -0.3927F, 0.0F));

        PartDefinition top1 = claw1.addOrReplaceChild("top1", CubeListBuilder.create().texOffs(10, 10).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition below1 = claw1.addOrReplaceChild("below1", CubeListBuilder.create().texOffs(10, 15).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0873F, 0.0F, 0.0F));

        PartDefinition leftClaw = body.addOrReplaceChild("leftClaw", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, -1.5F, -2.5F, 0.1309F, -0.1745F, 0.0F));

        PartDefinition arm2 = leftClaw.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(6, 19).addBox(-0.5F, -0.5F, -1.5F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition claw2 = leftClaw.addOrReplaceChild("claw2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.5F, -1.5F, -0.1309F, 0.3927F, 0.0F));

        PartDefinition top2 = claw2.addOrReplaceChild("top2", CubeListBuilder.create().texOffs(0, 10).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition below2 = claw2.addOrReplaceChild("below2", CubeListBuilder.create().texOffs(0, 15).addBox(-1.0F, 0.0F, -3.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0873F, 0.0F, 0.0F));

        PartDefinition leftleg1 = body.addOrReplaceChild("leftleg1", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 0.0F, -1.5F, 0.0F, 0.0F, -0.2182F));

        PartDefinition a1 = leftleg1.addOrReplaceChild("a1", CubeListBuilder.create().texOffs(12, 19).addBox(-0.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b1 = a1.addOrReplaceChild("b1", CubeListBuilder.create().texOffs(20, 16).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0908F));

        PartDefinition leftleg2 = body.addOrReplaceChild("leftleg2", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2182F));

        PartDefinition a2 = leftleg2.addOrReplaceChild("a2", CubeListBuilder.create().texOffs(20, 10).addBox(-0.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b2 = a2.addOrReplaceChild("b2", CubeListBuilder.create().texOffs(20, 17).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0908F));

        PartDefinition leftleg3 = body.addOrReplaceChild("leftleg3", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 0.0F, 1.5F, 0.0F, 0.0F, -0.2182F));

        PartDefinition a3 = leftleg3.addOrReplaceChild("a3", CubeListBuilder.create().texOffs(20, 11).addBox(-0.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b3 = a3.addOrReplaceChild("b3", CubeListBuilder.create().texOffs(20, 18).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0908F));

        PartDefinition leftleg4 = body.addOrReplaceChild("leftleg4", CubeListBuilder.create(), PartPose.offsetAndRotation(2.5F, 0.0F, 3.0F, 0.0F, 0.0F, -0.2182F));

        PartDefinition a4 = leftleg4.addOrReplaceChild("a4", CubeListBuilder.create().texOffs(12, 20).addBox(-0.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b4 = a4.addOrReplaceChild("b4", CubeListBuilder.create().texOffs(20, 19).addBox(0.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.5F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0908F));

        PartDefinition rightleg1 = body.addOrReplaceChild("rightleg1", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, 0.0F, -1.5F, 0.0F, 0.0F, 0.2182F));

        PartDefinition a5 = rightleg1.addOrReplaceChild("a5", CubeListBuilder.create().texOffs(20, 12).addBox(-2.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b5 = a5.addOrReplaceChild("b5", CubeListBuilder.create().texOffs(20, 20).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0908F));

        PartDefinition rightleg2 = body.addOrReplaceChild("rightleg2", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2182F));

        PartDefinition a6 = rightleg2.addOrReplaceChild("a6", CubeListBuilder.create().texOffs(20, 13).addBox(-2.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b6 = a6.addOrReplaceChild("b6", CubeListBuilder.create().texOffs(12, 21).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0908F));

        PartDefinition rightleg3 = body.addOrReplaceChild("rightleg3", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, 0.0F, 1.5F, 0.0F, 0.0F, 0.2182F));

        PartDefinition a7 = rightleg3.addOrReplaceChild("a7", CubeListBuilder.create().texOffs(20, 14).addBox(-2.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b7 = a7.addOrReplaceChild("b7", CubeListBuilder.create().texOffs(18, 21).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0908F));

        PartDefinition rightleg4 = body.addOrReplaceChild("rightleg4", CubeListBuilder.create(), PartPose.offsetAndRotation(-2.5F, 0.0F, 3.0F, 0.0F, 0.0F, 0.2182F));

        PartDefinition a8 = rightleg4.addOrReplaceChild("a8", CubeListBuilder.create().texOffs(20, 15).addBox(-2.5F, 0.0F, -0.5F, 3.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition b8 = a8.addOrReplaceChild("b8", CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -0.5F, 2.0F, 0.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.5F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0908F));

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(SulfurVentCrabRenderState state) {
        super.setupAnim(state);
        this.body.xRot = this.bodyDefaultXRot;
        this.body.zRot = this.bodyDefaultZRot;
        this.body.y = this.bodyDefaultY;

        float speed = Mth.clamp(state.walkAnimationSpeed, 0.0f, 1.0f);

        float swim = Mth.clamp(state.swimmingBlend, 0.0f, 1.0f);
        float rest = Mth.clamp(state.restingBlend, 0.0f, 1.0f);

        float walkPhase = state.walkAnimationPos * 0.6662f;
        float swimPhase = state.ageInTicks * (0.22f + 0.32f * speed);
        float restPhase = state.ageInTicks * 0.08f;

        float attackImpact = state.attacking ? getAttackImpact(state.attackProgress) : 0.0f;

        final float PI = Mth.PI;

        // Leg moving
        this.animateBlendedLeg(a1, b1, walkPhase, swimPhase, restPhase, speed, swim, rest, 1.0f);
        this.animateBlendedLeg(a2, b2, walkPhase + PI, swimPhase + PI, restPhase + 1.0f, speed, swim, rest, 1.0f);
        this.animateBlendedLeg(a3, b3, walkPhase, swimPhase, restPhase, speed, swim, rest, 1.0f);
        this.animateBlendedLeg(a4, b4, walkPhase + PI, swimPhase + PI, restPhase + 1.0f, speed, swim, rest, 1.0f);
        this.animateBlendedLeg(a5, b5, walkPhase + PI, swimPhase + PI, restPhase + 1.0f, speed, swim, rest, -1.0f);
        this.animateBlendedLeg(a6, b6, walkPhase, swimPhase, restPhase, speed, swim, rest, -1.0f);
        this.animateBlendedLeg(a7, b7, walkPhase + PI, swimPhase + PI, restPhase + 1.0f, speed, swim, rest, -1.0f);
        this.animateBlendedLeg(a8, b8, walkPhase, swimPhase, restPhase, speed, swim, rest, -1.0f);

        // Leg lifting
        float walkWeight = (1.0f - swim) * (1.0f - rest);
        float liftStrength = 0.25f * speed * walkWeight;

        this.animateLegLift(a1, b1, walkPhase, 1.0f, liftStrength);
        this.animateLegLift(a2, b2, walkPhase + PI, 1.0f, liftStrength);
        this.animateLegLift(a3, b3,  walkPhase, 1.0f, liftStrength);
        this.animateLegLift(a4, b4, walkPhase + PI, 1.0f, liftStrength);
        this.animateLegLift(a5, b5, walkPhase + PI, -1.0f, liftStrength);
        this.animateLegLift(a6, b6, walkPhase, -1.0f, liftStrength);
        this.animateLegLift(a7, b7, walkPhase + PI, -1.0f, liftStrength);
        this.animateLegLift(a8, b8, walkPhase, -1.0f, liftStrength);

        // Body animation
        this.body.y = bodyDefaultY;
        float swimBob = Mth.sin(state.ageInTicks * 0.35f) * (0.015f + 0.025f * speed) * swim * (1.0f - rest);
        float restBob = Mth.sin(restPhase) * 0.015f * rest;

        // Walking body movement
        float walkBob = Mth.sin(walkPhase * 2.0f) * 0.025f * speed * walkWeight;
        float walkPitch = Mth.cos(walkPhase) * 0.012f * speed * walkWeight;

        // Apply all body movements
        this.body.y += 0.10f * rest + swimBob + restBob + walkBob - 0.12f * attackImpact;

        this.body.xRot += walkPitch + 0.10f * attackImpact;

        this.turningAnimation(state);

        this.clawsAnimation(state, speed, swim, rest);
        this.walkingClawAnimation(walkPhase, speed, swim, rest, state.attacking);

        this.hurtAndDeathAnimation(state);
    }

    private void turningAnimation(SulfurVentCrabRenderState state) {
        float turn = state.turnAmount;
        float speed = Mth.clamp(state.walkAnimationSpeed, 0.0f, 1.0f);

        float movementWeight = speed * (state.isResting ? 0.0f : 1.0f);
        float leftScale = 1.0f - turn * 0.25f * movementWeight;
        float rightScale = 1.0f + turn * 0.25f * movementWeight;

        // Left legs
        this.scaleLeg(a1, b1, leftScale);
        this.scaleLeg(a2, b2, leftScale);
        this.scaleLeg(a3, b3, leftScale);
        this.scaleLeg(a4, b4, leftScale);

        // Right legs
        this.scaleLeg(a5, b5, rightScale);
        this.scaleLeg(a6, b6, rightScale);
        this.scaleLeg(a7, b7, rightScale);
        this.scaleLeg(a8, b8, rightScale);
    }

    private void clawsAnimation(SulfurVentCrabRenderState state, float walkSpeed, float swim, float rest) {
        float clawMotionWeight = Mth.lerp(swim, 1.0f, 0.2f);
        clawMotionWeight = Mth.lerp(rest, clawMotionWeight, 0.05f);

        float idleWeight = (1.0f - walkSpeed) * clawMotionWeight;

        float cycle = state.ageInTicks * 0.12f;
        float normal = 0.0873f;

        float open1 = (0.5f + 0.5f * Mth.sin(cycle)) * 0.14f * idleWeight;
        float open2 = (0.5f + 0.5f * Mth.sin(cycle + 0.6f)) * 0.14f * idleWeight;

        float attackOffset = state.attacking ? getAttackClawOffset(state.attackProgress) : 0.0f;

        below1.xRot = normal + open1 + attackOffset;
        below2.xRot = normal + open2 + attackOffset;
    }

    private void hurtAndDeathAnimation(SulfurVentCrabRenderState state) {
        if (state.deathTime > 0.0f) {
            this.deathAnimation(state);
        }
        else if (state.hurtProgress > 0.0f) {
            this.hurtAnimation(state);
        }
    }

    private void hurtAnimation(SulfurVentCrabRenderState state) {
        float weight = smoothStep(state.hurtProgress);

        // Recoil the body slightly.
        this.body.xRot += 0.12f * weight;
        this.body.y -= 0.12f * weight;

        // Left legs.
        this.applyHurtLeg(a1, b1,  1.0f, weight);
        this.applyHurtLeg(a2, b2,  1.0f, weight);
        this.applyHurtLeg(a3, b3,  1.0f, weight);
        this.applyHurtLeg(a4, b4,  1.0f, weight);

        // Right legs.
        this.applyHurtLeg(a5, b5, -1.0f, weight);
        this.applyHurtLeg(a6, b6, -1.0f, weight);
        this.applyHurtLeg(a7, b7, -1.0f, weight);
        this.applyHurtLeg(a8, b8, -1.0f, weight);

        // Close both pincers.
        below1.xRot -= 0.12f * weight;
        below2.xRot -= 0.12f * weight;
    }

    private void deathAnimation(SulfurVentCrabRenderState state) {
        float progress = Mth.clamp(state.deathTime / 20.0f, 0.0f, 1.0f);
        float weight = smoothStep(progress);

        // Settle the body.
        this.body.y += 0.30f * weight;

        // Left legs.
        this.collapseLeg(a1, b1,  1.0f, weight);
        this.collapseLeg(a2, b2,  1.0f, weight);
        this.collapseLeg(a3, b3,  1.0f, weight);
        this.collapseLeg(a4, b4,  1.0f, weight);

        // Right legs.
        this.collapseLeg(a5, b5, -1.0f, weight);
        this.collapseLeg(a6, b6, -1.0f, weight);
        this.collapseLeg(a7, b7, -1.0f, weight);
        this.collapseLeg(a8, b8, -1.0f, weight);

        // Close both pincers.
        below1.xRot = Mth.lerp(weight, below1.xRot, -0.0327f);
        below2.xRot = Mth.lerp(weight, below2.xRot, -0.0327f);
    }

    private void walkingClawAnimation(float phase, float speed, float swim, float rest, boolean attacking) {
        float weight = speed * (1.0f - swim) * (1.0f - rest) * (attacking ? 0.0f : 1.0f);
        float swing = Mth.sin(phase) * 0.1f * weight;

        rightClaw.yRot = 0.1745f + swing;
        leftClaw.yRot = -0.1745f - swing;
    }

    private void animateBlendedLeg(ModelPart a, ModelPart b, float walkPhase, float swimPhase, float restPhase, float speed, float swim, float rest, float direction) {
        float walkWeight = (1.0f - swim) * (1.0f - rest);
        float swimWeight = swim * (1.0f - rest);
        float restWeight = rest;

        // Walking
        float walkA = direction * Mth.cos(walkPhase) * speed * 0.75f;
        float walkB = direction * Mth.cos(walkPhase + 0.5f) * speed * 0.45f;

        // Swimming
        float swimAmount = 0.06f + 0.20f * speed;
        float swimA = direction * Mth.cos(swimPhase) * swimAmount * 0.45f;
        float swimB = direction * Mth.sin(swimPhase + 0.65f) * swimAmount * 0.25f;
        float swimAZ = direction * Mth.sin(swimPhase) * swimAmount * 0.75f;
        float swimBZ = direction * Mth.cos(swimPhase + 0.65f) * swimAmount * 0.45f;

        // Resting
        float movement = Mth.sin(restPhase) * 0.025f;
        float restA = direction * (0.15f + movement);
        float restB = direction * (-0.22f + movement);

        a.yRot = walkA * walkWeight + swimA * swimWeight + restA * restWeight;
        b.yRot = walkB * walkWeight + swimB * swimWeight + restB * restWeight;

        a.zRot = swimAZ * swimWeight;
        b.zRot = direction * 1.0908f + swimBZ * swimWeight;
    }

    private void scaleLeg(ModelPart a, ModelPart b, float scale) {
        a.yRot *= scale;
        b.yRot *= scale;
    }

    private void applyHurtLeg(ModelPart a, ModelPart b, float direction, float weight) {
        a.yRot += direction * 0.10f * weight;
        b.yRot -= direction * 0.15f * weight;
    }

    private void collapseLeg(ModelPart a, ModelPart b, float direction, float weight) {
        a.yRot = Mth.lerp(weight, a.yRot, direction * 0.10f);
        b.yRot = Mth.lerp(weight, b.yRot, direction * -0.25f);
    }

    private void animateLegLift(ModelPart a, ModelPart b, float phase, float direction, float strength) {
        float lift = Math.max(0.0f, Mth.sin(phase)) * strength;
        a.zRot -= direction * lift;
        b.zRot += direction * lift * 0.65F;
    }

    private static float getAttackClawOffset(float progress) {
        if (progress < 0.2f) {
            return 0.2f * smoothStep(progress / 0.2f);
        }
        if (progress < 0.45f) {
            float t = smoothStep((progress - 0.2f) / 0.25f);
            return 0.2f + (-0.12f - 0.20f) * t;
        }
        if (progress < 0.72f) {
            return -0.12f;
        }
        return -0.12f * (1.0f - smoothStep((progress - 0.72f) / 0.28f));
    }

    private static float smoothStep(float t) {
        t = Mth.clamp(t, 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    private static float getAttackImpact(float progress) {
        float snapIn = smoothStep((progress - 0.34f) / 0.08f);
        float snapOut = 1.0f - smoothStep((progress - 0.43f) / 0.08f);

        return snapIn * snapOut;
    }
}
