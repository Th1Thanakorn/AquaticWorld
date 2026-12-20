package com.thana.aquaticworld.entity.ai.behavior;

import com.thana.aquaticworld.entity.SulfurVentCrab;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

import java.util.Map;

public class RememberNearbyPlayer extends Behavior<LivingEntity> {

    private static final float PLAYER_DETECTION_DISTANCE_SQR = 36.0f;
    private static final long FLEE_MEMORY_DURATION = 60L;

    public RememberNearbyPlayer() {
        super(Map.of(
                MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.AVOID_TARGET, MemoryStatus.VALUE_ABSENT), 1, 1);
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long timestamp) {
        entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER)
                .filter(player -> !player.isCreative() && !player.isSpectator() && entity.distanceToSqr(player) <= PLAYER_DETECTION_DISTANCE_SQR)
                .ifPresent(player -> entity.getBrain().setMemoryWithExpiry(MemoryModuleType.AVOID_TARGET, player, FLEE_MEMORY_DURATION));
    }
}
