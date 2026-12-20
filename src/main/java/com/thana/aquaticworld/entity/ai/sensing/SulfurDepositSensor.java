package com.thana.aquaticworld.entity.ai.sensing;

import com.thana.aquaticworld.entity.SulfurVentCrab;
import com.thana.aquaticworld.registers.BlockRegisters;
import com.thana.aquaticworld.registers.BrainRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;

import java.util.Set;

public class SulfurDepositSensor extends Sensor<SulfurVentCrab> {

    private static final int HORIZONTAL_RADIUS = 8;
    private static final int VERTICAL_RADIUS = 3;

    private static final long MEMORY_DURATION = 200L;

    public SulfurDepositSensor() {
        super(40);
    }

    @Override
    protected void doTick(ServerLevel serverLevel, SulfurVentCrab crab) {
        var cooldown = BrainRegisters.SULFUR_INSPECT_COOLDOWN.get();
        var targetMemory = BrainRegisters.NEAREST_SULFUR_DEPOSIT.get();

        if (crab.getBrain().hasMemoryValue(cooldown)) {
            crab.getBrain().eraseMemory(targetMemory);
            return;
        }

        BlockPos origin = crab.blockPosition();
        BlockPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int dx = -HORIZONTAL_RADIUS; dx <= HORIZONTAL_RADIUS; dx++) {
            for (int dy = -VERTICAL_RADIUS; dy <= VERTICAL_RADIUS; dy++) {
                for (int dz = -HORIZONTAL_RADIUS; dz <= HORIZONTAL_RADIUS; dz++) {
                    BlockPos pos = origin.offset(dx, dy, dz);
                    if (!serverLevel.getBlockState(pos).is(BlockRegisters.SULFUR_DEPOSIT.get())) {
                        continue;
                    }
                    if (!serverLevel.getFluidState(pos.above()).is(FluidTags.WATER)) {
                        continue;
                    }
                    double distance = crab.distanceToSqr(pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = pos.immutable();
                    }
                }
            }
        }
        if (nearest != null) {
            crab.getBrain().setMemoryWithExpiry(targetMemory, nearest, MEMORY_DURATION);
        }
        else {
            crab.getBrain().eraseMemory(targetMemory);
        }
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(
                BrainRegisters.NEAREST_SULFUR_DEPOSIT.get(),
                BrainRegisters.SULFUR_INSPECT_COOLDOWN.get()
        );
    }
}
