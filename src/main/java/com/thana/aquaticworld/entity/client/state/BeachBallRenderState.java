package com.thana.aquaticworld.entity.client.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.item.DyeColor;

public class BeachBallRenderState extends EntityRenderState {

    public int primaryColor = DyeColor.WHITE.getId();
    public int secondaryColor = DyeColor.RED.getId();

    public float xRot = 0.0f;
    public float yRot = 0.0f;
    public float spin = 0.0f;
}
