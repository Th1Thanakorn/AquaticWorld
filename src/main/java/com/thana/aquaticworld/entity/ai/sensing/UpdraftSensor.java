package com.thana.aquaticworld.entity.ai.sensing;

import com.thana.aquaticworld.entity.SulfurVentCrab;
import com.thana.aquaticworld.entity.ai.SulfurVentCrabAi;
import com.thana.aquaticworld.registers.BrainRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public class UpdraftSensor extends Sensor<SulfurVentCrab> {

    public UpdraftSensor() {
        super(5);
    }

    @Override
    protected void doTick(ServerLevel level, SulfurVentCrab crab) {
        var targetMemory = BrainRegisters.UPDRAFT_COLUMN.get();
        if (SulfurVentCrabAi.isOnSeabed(level, crab)) {
            crab.getBrain().eraseMemory(targetMemory);
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(crab.getBoundingBox())) {
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.BUBBLE_COLUMN) && !state.getValue(BubbleColumnBlock.DRAG_DOWN)) {
                crab.getBrain().setMemory(targetMemory, pos.immutable());
                return;
            }
        }
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(BrainRegisters.UPDRAFT_COLUMN.get());
    }
}
