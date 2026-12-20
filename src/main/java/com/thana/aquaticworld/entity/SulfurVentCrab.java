package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.entity.ai.SulfurVentCrabAi;
import com.thana.aquaticworld.registers.BrainRegisters;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Set;

public class SulfurVentCrab extends WaterAnimal {

    private static final List<SensorType<? extends Sensor<? super SulfurVentCrab>>> SENSOR_TYPES = List.of(
            SensorType.NEAREST_PLAYERS,
            SensorType.NEAREST_LIVING_ENTITIES,
            BrainRegisters.SULFUR_DEPOSIT_SENSOR.get(),
            BrainRegisters.UPDRAFT_SENSOR.get()
    );

    private static final Brain.Provider<SulfurVentCrab> BRAIN_PROVIDER = Brain.provider(SENSOR_TYPES, var0 -> SulfurVentCrabAi.getActivities());

    private static final int ATTACK_ANIMATION_DURATION = 12;

    private int attackAnimationRemainingTicks = 0;

    public SulfurVentCrab(EntityType<? extends WaterAnimal> type, Level level) {
        super(type, level);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        AmphibiousPathNavigation nav = new AmphibiousPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void handleAirSupply(ServerLevel level, int preTickAirSupply) {
        this.setAirSupply(this.getMaxAirSupply());
    }

    // new Minecraft AI structure
    @Override
    protected Brain<? extends LivingEntity> makeBrain(Brain.Packed packedBrain) {
        Brain<SulfurVentCrab> brain = BRAIN_PROVIDER.makeBrain(this, packedBrain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.setActiveActivityToFirstValid(List.of(Activity.IDLE));
        return brain;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<SulfurVentCrab> getBrain() {
        return (Brain<SulfurVentCrab>) super.getBrain();
    }

    @Override
    public void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.getBrain().tick(level, this);
        SulfurVentCrabAi.updateActivity(this);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean wasHurt = super.hurtServer(level, source, damage);
        if (wasHurt && source.getEntity() instanceof LivingEntity attacker) {
            SulfurVentCrabAi.wasHurtBy(level, this, attacker);
        }
        return wasHurt;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (!(target instanceof LivingEntity)) {
            return false;
        }
        this.attackAnimationRemainingTicks = ATTACK_ANIMATION_DURATION;
        this.level().broadcastEntityEvent(this, EntityEvent.START_ATTACKING);
        return super.doHurtTarget(level, target);
    }

    @Override
    public void aiStep() {
        if (this.attackAnimationRemainingTicks > 0) {
            this.attackAnimationRemainingTicks--;
        }
        super.aiStep();
    }

    @Override
    public void handleEntityEvent(@EntityEvent.Value byte id) {
        if (id == EntityEvent.START_ATTACKING) {
            this.attackAnimationRemainingTicks = ATTACK_ANIMATION_DURATION;
        }
        else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isAttackAnimating() {
        return this.attackAnimationRemainingTicks > 0;
    }

    public float getAttackAnimationProgress(float partialTicks) {
        return (ATTACK_ANIMATION_DURATION + this.attackAnimationRemainingTicks + partialTicks) / ATTACK_ANIMATION_DURATION;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 8.0)
                .add(Attributes.MOVEMENT_SPEED, 0.12)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.8)
                .add(Attributes.ATTACK_DAMAGE, 2.0)
                .add(Attributes.FOLLOW_RANGE, 12.0)
                .add(Attributes.ARMOR, 1.0);
    }
}
