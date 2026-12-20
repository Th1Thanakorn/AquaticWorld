package com.thana.aquaticworld.entity.ai.goals;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

// Swimming on surface goal
public class SurfaceSwimmingGoal extends RandomSwimmingGoal {

    public SurfaceSwimmingGoal(PathfinderMob mob, double speedModifier, int interval) {
        super(mob, speedModifier, interval);
    }

    @Override
    public @Nullable Vec3 getPosition() {
        return this.findRandomSurface();
    }

    public Vec3 findRandomSurface() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = this.mob.getBlockX() + this.mob.getRandom().nextInt(17) - 8;
            int z = this.mob.getBlockZ() + this.mob.getRandom().nextInt(17) - 8;

            for (int dy = -8; dy <= 8; dy++) {
                pos.set(x, this.mob.getBlockY() + dy, z);
                FluidState fluidState = this.mob.level().getFluidState(pos);
                if (!fluidState.is(Fluids.WATER)) {
                    continue;
                }
                if (this.mob.level().getFluidState(pos.above()).is(FluidTags.WATER)) {
                    continue;
                }
                if (!this.mob.level().getBlockState(pos.above()).is(BlockTags.AIR)) {
                    continue;
                }

                double surfaceY = pos.getY() + fluidState.getHeight(this.mob.level(), pos);
                return new Vec3(x + 0.5d, surfaceY - this.mob.getBbHeight() * 0.5d, z + 0.5d);
            }
        }
        return null;
    }
}
