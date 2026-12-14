package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = AquaticWorld.MODID)
public class SpawnPlacements {

    private static final List<Block> SPAWNABLE_BLOCKS = List.of(
            Blocks.SNOW_BLOCK,
            Blocks.SNOW,
            Blocks.STONE,
            Blocks.ICE,
            Blocks.PACKED_ICE,
            Blocks.BLUE_ICE,
            Blocks.GRAVEL,
            Blocks.SAND
    );

    private static final SpawnPlacementType SEAL_PLACEMENT = new SpawnPlacementType() {

        @Override
        public BlockPos adjustSpawnPosition(LevelReader level, BlockPos candidate) {
            if (level.getBlockState(candidate).isAir() && level.getBlockState(candidate.below()).getFluidState().is(FluidTags.WATER)) {
                return candidate.below();
            }
            return candidate;
        }

        @Override
        public boolean isSpawnPositionOk(LevelReader level, BlockPos blockPos, @Nullable EntityType<?> entityType) {
            if (level.getBlockState(blockPos).getFluidState().is(FluidTags.WATER)) {
                return level.getBlockState(blockPos.above()).isAir();
            }
            if (!level.getBlockState(blockPos).isAir() || !level.getBlockState(blockPos.above()).isAir()) {
                return false;
            }

            BlockState ground = level.getBlockState(blockPos);
            if (!SPAWNABLE_BLOCKS.contains(ground)) return false;

            return isNearWater(blockPos, level);
        }
    };

    private static boolean isNearWater(BlockPos pos, LevelReader level) {
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                if (Math.abs(dx) + Math.abs(dz) > 4) {
                    continue;
                }

                for (int dy = -1; dy <= 1; ++dy) {
                    BlockPos checkPos = pos.offset(dx, dy, dz);
                    if (level.getBlockState(checkPos).getFluidState().is(Fluids.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void registerSpawnEvents(RegisterSpawnPlacementsEvent event) {
        event.register(EntityRegisters.SEAL.get(), SEAL_PLACEMENT, Heightmap.Types.WORLD_SURFACE, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
