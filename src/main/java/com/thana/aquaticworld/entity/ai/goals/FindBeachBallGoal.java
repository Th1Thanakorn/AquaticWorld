package com.thana.aquaticworld.entity.ai.goals;

import com.thana.aquaticworld.entity.BeachBall;
import com.thana.aquaticworld.entity.Seal;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

public class FindBeachBallGoal extends Goal {

    private final double speedMultiplier;
    private final Seal seal;
    private final int trackDistance;

    private BeachBall target;
    private int cooldown = 0;
    private int repathDelay = 0;

    public FindBeachBallGoal(Seal seal, double speedMultiplier, int trackDistance) {
        this.seal = seal;
        this.speedMultiplier = speedMultiplier;
        this.trackDistance = trackDistance;

        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.seal.isRemoved()) {
            return false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = 1000 + this.seal.level().getRandom().nextInt(200);
        this.target = this.getRandomBeachBall();

        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && !this.target.isRemoved() && this.seal.distanceToSqr(this.target) > 1.0d;
    }

    @Override
    public void start() {
        this.repathDelay = 0;
        this.seal.getNavigation().moveTo(this.target, this.speedMultiplier);
    }

    @Override
    public void tick() {
        if (this.target == null || this.target.isRemoved()) {
            return;
        }
        if (this.repathDelay-- <= 0) {
            this.seal.getNavigation().moveTo(this.target, this.speedMultiplier);
            this.repathDelay = 10;
        }
    }

    @Override
    public void stop() {
        this.seal.getNavigation().stop();
        this.target = null;
    }

    private BeachBall getRandomBeachBall() {
        List<BeachBall> list = this.seal.level().getEntitiesOfClass(BeachBall.class, this.seal.getBoundingBox().inflate(this.trackDistance), ball -> !ball.isRemoved());
        return list.isEmpty() ? null : list.get(this.seal.level().getRandom().nextInt(list.size()));
    }
}