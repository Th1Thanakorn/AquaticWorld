package com.thana.aquaticworld.entity.client.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class SulfurVentCrabRenderState extends LivingEntityRenderState {

    public boolean attacking;
    public boolean isResting;
    public float attackProgress;
    public float swimmingBlend;
    public float restingBlend;
    public float turnAmount;
    public float hurtProgress;
}
