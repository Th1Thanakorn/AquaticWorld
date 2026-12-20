package com.thana.aquaticworld.events;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.ai.goals.AttackSealGoal;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = AquaticWorld.MODID)
public class PolarBearEvents {

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof PolarBear bear)) {
            return;
        }
        boolean alreadyRegistered = bear.targetSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof AttackSealGoal);
        if (alreadyRegistered) {
            return;
        }
        bear.targetSelector.addGoal(4, new AttackSealGoal(bear));
    }
}