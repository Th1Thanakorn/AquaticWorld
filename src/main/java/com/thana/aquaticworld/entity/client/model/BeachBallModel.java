package com.thana.aquaticworld.entity.client.model;

import com.thana.aquaticworld.AquaticWorld;

import com.thana.aquaticworld.entity.client.state.BeachBallRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BeachBallModel extends EntityModel<BeachBallRenderState> {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "beach_ball"), "main");

    private final ModelPart body;
    private final ModelPart base;
    private final ModelPart primary;
    private final ModelPart secondary;

    public BeachBallModel(ModelPart root) {
        super(root);

        this.body = root.getChild("body");

        this.base = body.getChild("base");
        this.primary = body.getChild("primary");
        this.secondary = body.getChild("secondary");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition body = partdefinition.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 19.0F, 0.0F));

        PartDefinition base = body.addOrReplaceChild("base", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.0F))
                .texOffs(32, 18).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(32, 21).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition secondary = body.addOrReplaceChild("secondary", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -10.0F, 1.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 32).addBox(-2.0F, -10.0F, -7.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 1.0F));

        PartDefinition primary = body.addOrReplaceChild("primary", CubeListBuilder.create().texOffs(0, 18).addBox(2.0F, -10.0F, -3.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(16, 18).addBox(-6.0F, -10.0F, -3.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 1.0F));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(BeachBallRenderState state) {
        super.setupAnim(state);

        body.setRotation(-state.xRot * Mth.DEG_TO_RAD, (180.0F - state.yRot) * Mth.DEG_TO_RAD, state.spin * Mth.DEG_TO_RAD);
    }

    public ModelPart getBody() {
        return body;
    }

    public ModelPart getBase() {
        return base;
    }

    public ModelPart getPrimary() {
        return primary;
    }

    public ModelPart getSecondary() {
        return secondary;
    }
}