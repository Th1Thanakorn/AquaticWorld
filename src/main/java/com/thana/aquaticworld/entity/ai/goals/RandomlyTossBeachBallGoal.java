package com.thana.aquaticworld.entity.ai.goals;

import com.thana.aquaticworld.entity.BeachBall;
import com.thana.aquaticworld.entity.Seal;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class RandomlyTossBeachBallGoal extends Goal {

    private static final int TOSS_DELAY = 10;

    private final Seal seal;

    private BeachBall target;
    private int cooldown = 0;
    private int tossTicks = 0;

    public RandomlyTossBeachBallGoal(Seal seal) {
        this.seal = seal;
    }

    @Override
    public boolean canUse() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        }
        this.cooldown = 20 + this.seal.getRandom().nextInt(40);
        List<BeachBall> list = this.seal.level().getEntitiesOfClass(BeachBall.class, this.seal.getBoundingBox().inflate(1.5d), ball -> !ball.isRemoved());
        if (list.isEmpty()) {
            return false;
        }

        // 0.25 chance to play with the ball
        if (this.seal.getRandom().nextInt(4) == 0) {
            this.target = list.get(this.seal.getRandom().nextInt(list.size()));
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.target != null && !this.target.isRemoved() && this.tossTicks < TOSS_DELAY;
    }

    @Override
    public void start() {
        this.tossTicks = 0;
    }

    @Override
    public void tick() {
        if (this.target == null || this.target.isRemoved()) {
            return;
        }

        double dx = this.target.getX() - this.seal.getX();
        double dz = this.target.getZ() - this.seal.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);

        // face the ball
        if (length > 1.0e-6) {
            float yaw = (float) (Math.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0f;
            this.seal.setYRot(yaw);
            this.seal.setYBodyRot(yaw);
            this.seal.setYHeadRot(yaw);
        }

        this.tossTicks++;
        if (this.tossTicks >= TOSS_DELAY) {
            if (length < 1.0e-6) {
                double yaw = this.seal.getYRot() * Mth.DEG_TO_RAD;
                dx = -Mth.sin(yaw);
                dz = Mth.cos(yaw);
                length = 1.0;
            }

            // toss towards and slightly upwards
            Vec3 velocity = new Vec3(dx / length * 0.75, 0.4, dz / length * 0.75);
            this.target.toss(velocity);
        }
    }

    @Override
    public void stop() {
        this.target = null;
        this.tossTicks = 0;
    }
}
