package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.registers.EntityRegisters;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jspecify.annotations.Nullable;

public class BeachBall extends ThrowableProjectile {

    private static final double BOUNCE_STRENGTH = 0.55d;
    private static final double BOUNCE_DAMPING = 0.92d;
    private static final double MIN_BOUNCE_SPEED = 0.08d;
    private static final double FLOATING_FRACTION = 0.35;
    private static final double BUOYANCY_STRENGTH = 0.025;
    private static final double MAX_WATER_SPEED = 0.04;
    private static final double WATER_VERTICAL_DAMPING = 0.85;

    private static final EntityDataAccessor<Integer> PRIMARY_COLOR = SynchedEntityData.defineId(BeachBall.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SECONDARY_COLOR = SynchedEntityData.defineId(BeachBall.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SPIN_ANGLE = SynchedEntityData.defineId(BeachBall.class, EntityDataSerializers.FLOAT);

    public BeachBall(EntityType<BeachBall> type, Level level) {
        super(type, level);
    }

    public BeachBall(Level level, LivingEntity owner, DyeColor primaryColor, DyeColor secondaryColor) {
        this(EntityRegisters.BEACH_BALL.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1d, owner.getZ());
        this.setColors(primaryColor, secondaryColor);
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PRIMARY_COLOR, DyeColor.WHITE.getId());
        builder.define(SECONDARY_COLOR, DyeColor.RED.getId());
        builder.define(SPIN_ANGLE, 0.0f);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("PrimaryColor", this.getPrimaryColor().getId());
        output.putInt("SecondaryColor", this.getSecondaryColor().getId());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        DyeColor primaryColor = DyeColor.byId(input.getIntOr("PrimaryColor", DyeColor.WHITE.getId()));
        DyeColor secondaryColor = DyeColor.byId(input.getIntOr("SecondaryColor", DyeColor.RED.getId()));

        this.setColors(primaryColor, secondaryColor);
    }

    @Override
    protected double getDefaultGravity() {
        return isInWater() ? 0.0d : super.getDefaultGravity();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }

        // Floating physics
        double waterHeight = this.getFluidHeight(NeoForgeMod.WATER_TYPE.value());
        if (waterHeight > 0.0) {
            double submerged = Mth.clamp(waterHeight / getBbHeight(), 0.0, 1.0);
            Vec3 velocity = getDeltaMovement();
            double buoyancy = (submerged - FLOATING_FRACTION) * BUOYANCY_STRENGTH;
            double newY = (velocity.y + buoyancy) * WATER_VERTICAL_DAMPING;
            newY = Mth.clamp(newY, -MAX_WATER_SPEED, MAX_WATER_SPEED);
            setDeltaMovement(velocity.x, newY, velocity.z);
        }

        // Update spin
        Vec3 velocity = getDeltaMovement();
        double speed = velocity.length();
        if (speed > 0.02) {
            float angle = getEntityData().get(SPIN_ANGLE);
            angle = (angle + (float) speed * 15.0F) % 360.0F;
            getEntityData().set(SPIN_ANGLE, angle);
        }
    }

    @Override
    public void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);

        if (this.level().isClientSide()) {
            return;
        }

        Vec3 velocity = this.getDeltaMovement();
        Vec3 normal = hitResult.getDirection().getUnitVec3();
        double normalSpeed = velocity.dot(normal);

        if (normalSpeed >= 0.0) {
            return;
        }
        double restitution = -normalSpeed < MIN_BOUNCE_SPEED ? 0.0d : BOUNCE_STRENGTH;
        Vec3 bouncedVelocity = velocity.subtract(normal.scale((1.0 + restitution) * normalSpeed));
        bouncedVelocity = bouncedVelocity.scale(BOUNCE_DAMPING);
        this.setDeltaMovement(bouncedVelocity);
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return !this.isRemoved() && other != this;
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    private void setColors(DyeColor primaryColor, DyeColor secondaryColor) {
        this.getEntityData().set(PRIMARY_COLOR, primaryColor.getId());
        this.getEntityData().set(SECONDARY_COLOR, secondaryColor.getId());
    }

    public DyeColor getPrimaryColor() {
        return DyeColor.byId(this.getEntityData().get(PRIMARY_COLOR));
    }

    public DyeColor getSecondaryColor() {
        return DyeColor.byId(this.getEntityData().get(SECONDARY_COLOR));
    }

    public float getSpinAngle() {
        return this.getEntityData().get(SPIN_ANGLE);
    }
}
