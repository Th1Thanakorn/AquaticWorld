package com.thana.aquaticworld.entity.ai.goals;

import com.thana.aquaticworld.entity.Seal;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.level.Level;

// For polar bears to attack seals
public class AttackSealGoal extends NearestAttackableTargetGoal<Seal> {

    private final PolarBear bear;

    public AttackSealGoal(PolarBear bear) {
        super(bear, Seal.class, true, (target, level) -> {
            if(!(target instanceof Seal seal)) return false;
            return willAttack(seal);
        });
        this.bear = bear;
    }

    @Override
    public boolean canUse() {
        return !this.bear.isBaby() && super.canUse();
    }

    private static boolean willAttack(Seal seal) {
        return seal.isInWater() || isRestingOnIce(seal, seal.level());
    }

    private static boolean isRestingOnIce(Seal seal, Level level) {
        return seal.onGround() && seal.getDeltaMovement().horizontalDistanceSqr() < 0.0025 && level.getBlockState(seal.blockPosition().below()).is(BlockTags.ICE);
    }
}
