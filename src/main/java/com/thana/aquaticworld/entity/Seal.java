package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.sound.SoundRegisters;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class Seal extends Animal {

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Seal.class, EntityDataSerializers.INT);

    public Seal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        if(!level.isClientSide()) {
            setVariant(getRandom().nextBoolean() ? Variant.WHITE : Variant.BLACK);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10).add(Attributes.MOVEMENT_SPEED, 0.2f).add(Attributes.FOLLOW_RANGE, 16.0f);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (this.isInWater() && this.getDeltaMovement().lengthSqr() > 0.01 && this.getRandom().nextInt(200) == 0) {
               this.playSound(SoundRegisters.SEAL_SWIM.value(), 0.7f, 0.9f + random.nextFloat() * 0.2f);
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);

        entityData.define(DATA_VARIANT, Variant.WHITE.id);
    }

    @Override
    public PathNavigation createNavigation(Level level) {
        AmphibiousPathNavigation nav = new AmphibiousPathNavigation(this, level);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.3f));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0f));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1f, this::isFood, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1f));
        this.goalSelector.addGoal(5, new RandomSwimmingGoal(this, 1.0f, 40));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8f));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(Items.COD) || itemStack.is(Items.SALMON);
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        Seal child = EntityRegisters.SEAL.get().create(serverLevel, EntitySpawnReason.BREEDING);
        if (child != null) {
            child.setVariant(this.getVariant());
            child.setBaby(true);
        }
        return child;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("SealVariant", this.getVariant().id);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);

        this.setVariant(Variant.byId(input.getIntOr("SealVariant", 0)));
    }

    @Override
    public SoundEvent getAmbientSound() {
        return this.isBaby() ? SoundRegisters.SEAL_BABY_AMBIENT.value() : SoundRegisters.SEAL_AMBIENT.value();
    }

    @Override
    public SoundEvent getHurtSound(DamageSource source) {
        return SoundRegisters.SEAL_HURT.value();
    }

    @Override
    public SoundEvent getDeathSound() {
        return SoundRegisters.SEAL_DEATH.value();
    }

    public Variant getVariant() {
        return Variant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(Variant variant) {
        this.entityData.set(DATA_VARIANT, variant.id);
    }

    public enum Variant {
        WHITE(0),
        BLACK(1);

        private final int id;

        Variant(int id) {
            this.id = id;
        }

        public static Variant byId(int id) {
            return id == 1 ? BLACK : WHITE;
        }
    }
}
