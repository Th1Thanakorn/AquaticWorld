package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.registers.BlockRegisters;
import com.thana.aquaticworld.registers.EntityRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = AquaticWorld.MODID)
public class SpawnPlacements {

    public static final List<Block> SEAL_VALID_SURFACE = List.of(
            Blocks.GRAVEL,
            Blocks.ICE,
            Blocks.PACKED_ICE,
            Blocks.BLUE_ICE,
            Blocks.SNOW,
            Blocks.SNOW_BLOCK
    );

    private static final SpawnPlacementType SEAL_PLACEMENT = (level, blockPos, entityType) -> {
        if (!level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty() || !level.getBlockState(blockPos.above()).getCollisionShape(level, blockPos.above()).isEmpty()) {
            return false;
        }
        if (level.getFluidState(blockPos.below()).is(FluidTags.WATER) || level.getFluidState(blockPos).is(FluidTags.WATER)) {
            return true;
        }

        BlockState ground = level.getBlockState(blockPos.below());
        boolean suitableGround = ground.is(BlockTags.SAND) || ground.is(BlockTags.BASE_STONE_OVERWORLD) || SEAL_VALID_SURFACE.contains(ground.getBlock());
        if (!suitableGround) return false;

        return isNearWater(blockPos, level);
    };

    private static boolean checkCrabSpawnRules(EntityType<SulfurVentCrab> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        BlockPos floor = pos.below();
        return level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP);
    }

    public static boolean isNearWater(BlockPos pos, LevelReader level) {
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                if (Math.abs(dx) + Math.abs(dz) > 4) {
                    continue;
                }

                for (int dy = -2; dy <= 1; ++dy) {
                    BlockPos checkPos = pos.offset(dx, dy, dz);
                    if (level.getBlockState(checkPos).getFluidState().is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hasNearbySulfurDeposit(LevelReader level, BlockPos pos) {
        for (int dx = -6; dx <= 6; dx++) {
            for (int dy = -2; dy <= 2; dy++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos checkPos = pos.offset(dx, dy, dz);
                    if (level.getBlockState(checkPos).is(BlockRegisters.SULFUR_DEPOSIT.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void registerSpawnEvents(RegisterSpawnPlacementsEvent event) {
        event.register(EntityRegisters.SEAL.get(), SEAL_PLACEMENT, Heightmap.Types.WORLD_SURFACE, (type, level, reason, pos, random) -> random.nextFloat() < 0.05f, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(EntityRegisters.SULFUR_VENT_CRAB.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, SpawnPlacements::checkCrabSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
