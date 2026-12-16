package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.registers.DataComponentRegisters;
import com.thana.aquaticworld.registers.EntityRegisters;
import com.thana.aquaticworld.registers.ItemRegisters;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

public class BeachBall extends ThrowableProjectile {

    // bouncing
    private static final double BOUNCE_STRENGTH = 0.45d;
    private static final double BOUNCE_DAMPING = 0.92d;
    private static final double MIN_BOUNCE_SPEED = 0.08d;
    private static final double GROUND_FRICTION = 0.85d;
    private static final double REST_SPEED_SQR = 0.0001d;
    private boolean restingOnGround = false;

    // floating
    private static final double FLOATING_FRACTION = 0.45d;
    private static final double WATER_VERTICAL_DAMPING = 0.95d;
    private static final double MAX_WATER_SPEED = 0.04d;

    // spinning
    private static final double SPINNING_THRESHOLD = 0.02d;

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
    public void tick() {
        super.tick();

        double waterHeight = getFluidHeight(NeoForgeMod.WATER_TYPE.value());
        boolean inWater = waterHeight > 0.0;

        if (!this.level().isClientSide()) {
            if (inWater) {
                this.restingOnGround = false;
                this.setNoGravity(false);
            }
            else {
                boolean supported = !this.level().noBlockCollision(this, this.getBoundingBox().move(0.0, -0.02, 0.0));
                if (supported && Math.abs(getDeltaMovement().y) < MIN_BOUNCE_SPEED) {
                    this.restingOnGround = true;
                    this.setNoGravity(true);
                }
                else if (!supported) {
                    this.restingOnGround = false;
                    this.setNoGravity(false);
                }
                if (this.restingOnGround) {
                    Vec3 velocity = getDeltaMovement();
                    double vx = velocity.x * GROUND_FRICTION;
                    double vz = velocity.z * GROUND_FRICTION;
                    if (vx * vx + vz * vz < REST_SPEED_SQR) {
                        vx = 0.0;
                        vz = 0.0;
                    }
                    this.setDeltaMovement(vx, 0.0, vz);
                }
            }
        }

        // Buoyancy physics
        if (inWater) {
            double submerged = Mth.clamp(waterHeight / getBbHeight(), 0.0, 1.0);
            Vec3 velocity = getDeltaMovement();
            double gravity = getDefaultGravity();
            double buoyancy = gravity * submerged / FLOATING_FRACTION;
            double newY = (velocity.y + buoyancy) * WATER_VERTICAL_DAMPING;
            newY = Mth.clamp(newY, -MAX_WATER_SPEED, MAX_WATER_SPEED);
            setDeltaMovement(velocity.x, newY, velocity.z);
        }

        if (this.level().isClientSide()) {
            return;
        }

        // Update spin.
        double vx = this.getDeltaMovement().x;
        double vz = this.getDeltaMovement().z;
        if (!inWater && vx * vx + vz * vz > SPINNING_THRESHOLD * SPINNING_THRESHOLD) {
            float angle = getEntityData().get(SPIN_ANGLE);
            angle = (angle + (float) this.getDeltaMovement().length() * 11.0f) % 360.0f;
            getEntityData().set(SPIN_ANGLE, angle);
        }
    }

    // Bouncing mechanics
    @Override
    public void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);

        if (level().isClientSide()) {
            return;
        }

        Vec3 velocity = getDeltaMovement();
        Vec3 normal = hitResult.getDirection().getUnitVec3();

        double normalSpeed = velocity.dot(normal);

        if (normalSpeed >= 0.0) {
            return;
        }

        double supportDistance;
        if (normal.y > 0.5) {
            supportDistance = 0.0;
        }
        else if (normal.y < -0.5) {
            supportDistance = getBbHeight();
        }
        else {
            supportDistance = getBbWidth() * 0.5;
        }

        setPos(hitResult.getLocation().add(normal.scale(supportDistance + 0.001)));

        Vec3 tangentVelocity = velocity.subtract(normal.scale(normalSpeed));
        double impactSpeed = -normalSpeed;
        if (impactSpeed < MIN_BOUNCE_SPEED) {
            if (normal.y > 0.5) {
                this.restingOnGround = true;
                this.setNoGravity(true);
                this.setDeltaMovement(tangentVelocity.x * GROUND_FRICTION, 0.0, tangentVelocity.z * GROUND_FRICTION);
            }
            else {
                this.setDeltaMovement(tangentVelocity.scale(BOUNCE_DAMPING));
            }
            return;
        }

        Vec3 bouncedVelocity = tangentVelocity.add(normal.scale(impactSpeed * BOUNCE_STRENGTH));
        bouncedVelocity = bouncedVelocity.scale(BOUNCE_DAMPING);
        setDeltaMovement(bouncedVelocity);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        InteractionResult parentResult = super.interact(player, hand, location);

        if (parentResult.consumesAction()) {
            return parentResult;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        ItemStack heldStack = player.getItemInHand(hand);
        ItemStack result = new ItemStack(ItemRegisters.BEACH_BALL.get());

        result.set(DataComponentRegisters.PRIMARY_COLOR, this.getPrimaryColor());
        result.set(DataComponentRegisters.SECONDARY_COLOR, this.getSecondaryColor());

        boolean success;
        if (heldStack.isEmpty()) {
            player.setItemInHand(hand, result);
            success = true;
        }
        else {
            success = player.getInventory().add(result);
            if (!success) {
                ItemEntity dropped = player.drop(result, false, Prediction.PREDICTED);
                success = dropped != null;
                if (dropped != null) {
                    dropped.setNoPickUpDelay();
                    dropped.setTarget(player.getUUID());
                }
            }
        }

        if (!success) {
            return InteractionResult.FAIL;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7f + 1.0f) * 0.2f);
        player.containerMenu.broadcastChanges();
        this.discard();

        return InteractionResult.SUCCESS;
    }

    @Override
    public void push(Entity entity) {
        super.push(entity);
        if (!this.level().isClientSide()) {
            this.syncVelocity = true;
            entity.syncVelocity = true;

            this.restingOnGround = false;
            this.setNoGravity(false);
        }
    }

    @Override
    public boolean isPushable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public float getPickRadius() {
        return 0.0f;
    }

    @Override
    public float getAirDrag() {
        return 0.99f;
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

    public void toss(Vec3 velocity) {
        if (this.level().isClientSide()) {
            return;
        }

        this.restingOnGround = false;
        this.setNoGravity(false);
        this.setDeltaMovement(velocity);
        this.syncVelocity = true;
    }
}
