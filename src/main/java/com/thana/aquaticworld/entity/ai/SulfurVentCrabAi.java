package com.thana.aquaticworld.entity.ai;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.thana.aquaticworld.entity.SulfurVentCrab;
import com.thana.aquaticworld.entity.ai.behavior.RememberNearbyPlayer;
import com.thana.aquaticworld.registers.BlockRegisters;
import com.thana.aquaticworld.registers.BrainRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class SulfurVentCrabAi {

    private static final float IDLE_SPEED = 0.4f;
    private static final float FLEE_SPEED = 1.3f;
    private static final float ATTACK_SPEED = 0.9f;

    private static final int ATTACK_INTERVAL = 32;
    private static final long ATTACK_MEMORY_DURATION = 200L;

    private static final Activity RETURN_TO_SEABED = new Activity("return_to_seabed");

    public static List<ActivityData<SulfurVentCrab>> getActivities() {
        return List.of(
                initCoreData(),
                initIdleActivity(),
                initFightActivity(),
                initAvoidActivity(),
                initInvestigateActivity(),
                initRestActivity(),
                initReturnToSeabedActivity()
        );
    }

    public static void updateActivity(SulfurVentCrab crab) {
        crab.getBrain().setActiveActivityToFirstValid(
                List.of(Activity.FIGHT, Activity.AVOID, RETURN_TO_SEABED, Activity.INVESTIGATE, Activity.REST, Activity.IDLE)
        );
        crab.setAggressive(crab.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
    }

    private static ActivityData<SulfurVentCrab> initCoreData() {
        return ActivityData.create(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }

    private static ActivityData<SulfurVentCrab> initAvoidActivity() {
        return ActivityData.create(Activity.AVOID, 10, ImmutableList.of(SetWalkTargetAwayFrom.entity(MemoryModuleType.AVOID_TARGET, FLEE_SPEED, 10, true)), MemoryModuleType.AVOID_TARGET);
    }

    private static ActivityData<SulfurVentCrab> initFightActivity() {
        return ActivityData.create(Activity.FIGHT, 10, ImmutableList.of(SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(ATTACK_SPEED), MeleeAttack.create(ATTACK_INTERVAL), StopAttackingIfTargetInvalid.create()), MemoryModuleType.ATTACK_TARGET);
    }

    private static ActivityData<SulfurVentCrab> initInvestigateActivity() {
        return ActivityData.create(Activity.INVESTIGATE, 10, ImmutableList.of(new InvestigateSulfurDeposit()), BrainRegisters.NEAREST_SULFUR_DEPOSIT.get());
    }

    private static ActivityData<SulfurVentCrab> initRestActivity() {
        return ActivityData.create(Activity.REST, 10, ImmutableList.of(new RestOnSeabed()), BrainRegisters.RESTING.get());
    }

    private static ActivityData<SulfurVentCrab> initIdleActivity() {
        return ActivityData.create(Activity.IDLE, 10, ImmutableList.of(new RememberNearbyPlayer(), createMovementBehaviors(), new TryResting()));
    }

    private static ActivityData<SulfurVentCrab> initReturnToSeabedActivity() {
        return ActivityData.create(RETURN_TO_SEABED, 10, ImmutableList.of(new ReturnToSeabed()), Set.of(Pair.of(BrainRegisters.UPDRAFT_COLUMN.get(), MemoryStatus.VALUE_PRESENT)));
    }

    private static RunOne<SulfurVentCrab> createMovementBehaviors() {
        return new RunOne<>(ImmutableList.of(
                Pair.of(RandomStroll.stroll(2 * IDLE_SPEED), 2),
                Pair.of(RandomStroll.swim(IDLE_SPEED), 2),
                Pair.of(SetEntityLookTarget.create(6.0f), 1),
                Pair.of(new DoNothing(30, 60), 1)
        ));
    }

    public static void wasHurtBy(ServerLevel level, SulfurVentCrab crab, LivingEntity attacker) {
        if (!Sensor.isEntityAttackable(level, crab, attacker)) {
            return;
        }
        crab.getBrain().eraseMemory(MemoryModuleType.AVOID_TARGET);
        crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        crab.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        crab.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, attacker, ATTACK_MEMORY_DURATION);
    }

    public static boolean isOnSeabed(ServerLevel level, SulfurVentCrab crab) {
        BlockPos feet = crab.blockPosition();
        BlockPos floor = feet.below();

        return level.getFluidState(feet).is(FluidTags.WATER) && level.getFluidState(feet.above()).is(FluidTags.WATER) && level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    // Find nearby sulfur deposit block
    private static class InvestigateSulfurDeposit extends Behavior<SulfurVentCrab> {

        private static final float INVESTIGATE_SPEED = 1.1f;
        private static final int INSPECT_DURATION = 60;

        private BlockPos target = null;
        private int inspectTicks = 0;
        private boolean completed = false;

        public InvestigateSulfurDeposit() {
            super(Map.of(
                    BrainRegisters.NEAREST_SULFUR_DEPOSIT.get(), MemoryStatus.VALUE_PRESENT,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_ABSENT
            ), 100);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, SulfurVentCrab crab) {
            return crab.getBrain().getMemory(BrainRegisters.NEAREST_SULFUR_DEPOSIT.get()).filter(pos -> level.getBlockState(pos).is(BlockRegisters.SULFUR_DEPOSIT.get())).isPresent();
        }

        @Override
        protected void start(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            this.target = crab.getBrain().getMemory(BrainRegisters.NEAREST_SULFUR_DEPOSIT.get()).orElse(null);
            this.inspectTicks = 0;
            this.completed = false;

            if (this.target == null) {
                return;
            }
            crab.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, INVESTIGATE_SPEED, 1));
            crab.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.target));
        }

        @Override
        protected boolean canStillUse(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            return !this.completed && this.target != null && level.getBlockState(this.target).is(BlockRegisters.SULFUR_DEPOSIT.get()) && !crab.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && !crab.getBrain().hasMemoryValue(MemoryModuleType.AVOID_TARGET);
        }

        @Override
        protected void tick(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            if (this.target == null) {
                return;
            }

            double distance = crab.distanceToSqr(this.target.getX() + 0.5, this.target.getY() + 1.5, this.target.getZ() + 0.5);
            if (distance <= 2.0) {
                crab.getNavigation().stop();
                crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                crab.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(this.target));
                this.inspectTicks++;
                if (this.inspectTicks >= INSPECT_DURATION) {
                    this.finishInspection(crab);
                }
            }
        }

        @Override
        protected void stop(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            crab.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
            this.target = null;
        }

        private void finishInspection(SulfurVentCrab crab) {
            crab.getBrain().setMemoryWithExpiry(BrainRegisters.SULFUR_INSPECT_COOLDOWN.get(), Unit.INSTANCE, 400L);
            crab.getBrain().eraseMemory(BrainRegisters.NEAREST_SULFUR_DEPOSIT.get());
            this.completed = true;
        }
    }

    // Should rest on seabed or not
    private static class TryResting extends Behavior<SulfurVentCrab> {

        private static final int REST_CHANCE = 200;

        private static final int MIN_REST_TICKS = 60;
        private static final int MAX_REST_TICKS = 140;

        public TryResting() {
            super(Map.of(
                    BrainRegisters.RESTING.get(), MemoryStatus.VALUE_ABSENT,
                    BrainRegisters.RESTING_COOLDOWN.get(), MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_ABSENT,
                    BrainRegisters.NEAREST_SULFUR_DEPOSIT.get(), MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT
            ));
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, SulfurVentCrab crab) {
            return isOnSeabed(level, crab) && level.getRandom().nextInt(REST_CHANCE) == 0;
        }

        @Override
        protected void start(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            crab.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

            int duration = MIN_REST_TICKS + level.getRandom().nextInt(MAX_REST_TICKS - MIN_REST_TICKS);
            crab.getBrain().setMemoryWithExpiry(BrainRegisters.RESTING.get(), Unit.INSTANCE, duration);
            crab.getBrain().setMemoryWithExpiry(BrainRegisters.RESTING_COOLDOWN.get(), Unit.INSTANCE, duration + 400L + level.getRandom().nextInt(200));
        }
    }

    // Make crabs rest on the seabed
    private static class RestOnSeabed extends Behavior<SulfurVentCrab> {

        public RestOnSeabed() {
            super(Map.of(
                    BrainRegisters.RESTING.get(), MemoryStatus.VALUE_PRESENT
            ), 140);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, SulfurVentCrab crab) {
            return isOnSeabed(level, crab);
        }

        @Override
        protected void start(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            crab.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            return isOnSeabed(level, crab) && crab.getBrain().hasMemoryValue(BrainRegisters.RESTING.get());
        }

        @Override
        protected void tick(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
        }

        @Override
        protected void stop(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            if (!isOnSeabed(level, crab)) {
                crab.getBrain().eraseMemory(BrainRegisters.RESTING.get());
            }
        }
    }

    // Makes crabs go against the bubble column
    private static class ReturnToSeabed extends Behavior<SulfurVentCrab> {

        private static final double DESCENT_SPEED = 0.12d;

        public ReturnToSeabed() {
            super(Map.of(
                    BrainRegisters.UPDRAFT_COLUMN.get(), MemoryStatus.VALUE_PRESENT,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_ABSENT
            ), 12000);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, SulfurVentCrab crab) {
            return !isOnSeabed(level, crab);
        }

        @Override
        protected void start(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            crab.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            crab.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            return crab.getBrain().hasMemoryValue(BrainRegisters.UPDRAFT_COLUMN.get()) && !isOnSeabed(level, crab);
        }

        @Override
        protected void tick(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
            if (isOnSeabed(level, crab)) {
                crab.getBrain().eraseMemory(BrainRegisters.UPDRAFT_COLUMN.get());
                return;
            }

            Vec3 velocity = crab.getDeltaMovement();
            crab.setDeltaMovement(velocity.x * 0.8, -DESCENT_SPEED, velocity.z * 0.8);
        }

        @Override
        protected void stop(ServerLevel level, SulfurVentCrab crab, long timestamp) {
            crab.getNavigation().stop();
        }
    }
}
