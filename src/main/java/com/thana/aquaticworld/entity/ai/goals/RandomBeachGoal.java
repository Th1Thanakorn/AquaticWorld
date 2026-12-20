package com.thana.aquaticworld.entity.ai.goals;

import com.thana.aquaticworld.entity.Seal;
import com.thana.aquaticworld.entity.SpawnPlacements;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public class RandomBeachGoal extends Goal {

    private final double speedModifier;
    private final Seal seal;

    private int cooldown = 0;
    private int timeout = 0;
    private BlockPos target = null;

    public RandomBeachGoal(Seal seal, double speedModifier) {
        this.seal = seal;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!this.seal.isInWater()) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = 100 + this.seal.getRandom().nextInt(200);
        this.target = this.findBeachPosition();

        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && this.timeout > 0 && !this.seal.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.timeout = 400;
        this.seal.setBeachPosition(this.target);
        this.seal.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY(), this.target.getZ() + 0.5, this.speedModifier);
    }

    @Override
    public void tick() {
        this.timeout--;
    }

    @Override
    public void stop() {
        if (this.target != null) {
            if (this.target.distToCenterSqr(this.seal.blockPosition().getX(), this.seal.blockPosition().getY(), this.seal.blockPosition().getZ()) < 9.0d) {
                this.seal.setShoreExitTicks(2400 + this.seal.getRandom().nextInt(3601)); // stays about 2-5 mins
            }
        }

        this.seal.setBeachPosition(null);
        this.target = null;
    }

    public BlockPos findBeachPosition() {
        BlockPos origin = this.seal.blockPosition();
        for (int attempt = 0; attempt < 24; attempt++) {
            int x = origin.getX() + this.seal.getRandom().nextInt(17) - 8;
            int z = origin.getZ() + this.seal.getRandom().nextInt(17) - 8;
            int y = origin.getY() + this.seal.getRandom().nextInt(7) - 3;

            for (int dy = -2; dy <= 2; dy++) {
                BlockPos feet = new BlockPos(x, y + dy, z);

                BlockPos headPos = feet.above();
                BlockPos groundPos = feet.below();
                if (!this.seal.level().getBlockState(feet).getCollisionShape(this.seal.level(), feet).isEmpty()) {
                    continue;
                }
                if (!this.seal.level().getBlockState(headPos).getCollisionShape(this.seal.level(), headPos).isEmpty()) {
                    continue;
                }

                BlockState groundState = this.seal.level().getBlockState(groundPos);
                boolean suitable = groundState.is(BlockTags.BASE_STONE_OVERWORLD) || groundState.is(BlockTags.SAND) || SpawnPlacements.SEAL_VALID_SURFACE.contains(groundState.getBlock());
                if (!suitable) continue;

                if (!SpawnPlacements.isNearWater(feet, this.seal.level())) {
                    continue;
                }

                return feet;
            }
        }
        return null;
    }
}
