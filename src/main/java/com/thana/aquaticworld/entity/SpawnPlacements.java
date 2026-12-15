package com.thana.aquaticworld.entity;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.registers.EntityRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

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

    @SubscribeEvent
    public static void registerSpawnEvents(RegisterSpawnPlacementsEvent event) {
        System.out.println("[AquaticWorld] Registering test spawn placement!");

        event.register(EntityRegisters.SEAL.get(), SEAL_PLACEMENT, Heightmap.Types.WORLD_SURFACE, (type, level, reason, pos, random) -> random.nextFloat() < 0.05f, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
