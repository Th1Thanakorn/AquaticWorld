package com.thana.aquaticworld.worldgen.features;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.block.MicrobialMatBlock;
import com.thana.aquaticworld.registers.BlockRegisters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MicrobialMatFeature implements Feature {

    public static final MapCodec<MicrobialMatFeature> CODEC = MapCodec.unit(new MicrobialMatFeature());
    private static final ResourceKey<Biome> VENT_BIOME = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    private static final int CELL_SIZE = VentFloorPatternFeature.CELL_SIZE;
    private static final int MIN_CENTER_DISTANCE = VentFloorPatternFeature.MIN_CENTER_DISTANCE;

    private static final long CENTER_SALT = VentFloorPatternFeature.CENTER_SALT;
    private static final long SHAPE_SALT = VentFloorPatternFeature.SHAPE_SALT;

    private static final long PATCH_SALT = 0x398B17E4D2A65C0FL;
    private static final long PLACEMENT_SALT = 0x62D4A9F18B3C750EL;
    private static final long COLOR_SALT = 0x17E5B3C9A46D820FL;

    @Override
    public @NotNull MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos origin) {
        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        long seed = level.getSeed();

        List<Center> centers = collectCenters(seed, minX, minZ);
        if (centers.size() < 2) {
            return false;
        }

        boolean changed = false;
        for (int x = minX; x < minX + 16; ++x) {
            for (int z = minZ; z < minZ + 16; ++z) {
                int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (floorY < level.getMinY() || floorY >= level.getMaxY()) {
                    continue;
                }

                BlockPos pos = new BlockPos(x, floorY, z);
                if (!level.getBiome(pos).is(VENT_BIOME)) {
                    continue;
                }

                BlockState blockState = level.getBlockState(pos);
                if (!isSuitableMatFloor(blockState) || !blockState.isFaceSturdy(level, pos, Direction.UP)) {
                    continue;
                }
                if (blockState.is(Blocks.MAGMA_BLOCK) || blockState.is(Blocks.SULFUR)) {
                    continue;
                }

                BlockPos matPos = pos.above();
                if (!level.getFluidState(matPos).is(FluidTags.WATER)) {
                    continue;
                }

                CenterPair pair = nearestTwoCenters(centers, x, z);
                if (pair == null) {
                    continue;
                }

                double radialBase = 2.0d * pair.nearestDist() / (pair.nearestDist() + pair.secondDist());
                double radialWarp =  valueNoise(seed ^ SHAPE_SALT, x / 22.0d, z / 22.0d) * 0.035d * Mth.sin(Mth.PI * radialBase);
                double radial = Mth.clamp(radialBase + radialWarp, 0.0, 1.0);
                double baseDensity = densityAt(radial);
                if (baseDensity <= 0.0) {
                    continue;
                }

                double coarsePatch = valueNoise(seed ^ PATCH_SALT, x / 6.5d, z / 6.5d);
                double finePatch = valueNoise(seed ^ (PATCH_SALT + 1L), x / 2.2d, z / 2.2d);
                double patchSignal = Mth.clamp(((coarsePatch * 0.75d + finePatch * 0.25d) + 1.0d) * 0.5d, 0.0d, 1.0d);
                double clusterFactor = 0.20d + 0.80d * smoothstep((patchSignal - 0.20d) / 0.65d);
                double placementChance = baseDensity * clusterFactor;
                if (hashUnit(seed ^ PLACEMENT_SALT, x, z) >= placementChance) {
                    continue;
                }

                int color = chooseColor(seed, x, z, radial);
                BlockState matState = BlockRegisters.MICROBIAL_MAT.get().defaultBlockState().setValue(MicrobialMatBlock.COLOR, color).setValue(BlockStateProperties.WATERLOGGED, true);
                this.setBlock(level, matPos, matState);
                changed = true;
            }
        }

        return changed;
    }

    private static double densityAt(double radial) {
        if (radial < 0.12d) {
            double t = radial / 0.12d;
            return Mth.lerp(smoothstep(t), 0.025d, 0.08d);
        }
        if (radial < 0.35d) {
            double t = (radial - 0.12d) / (0.35d - 0.12d);
            return Mth.lerp(smoothstep(t), 0.08d, 0.68d);
        }
        if (radial < 0.60d) {
            double t = (radial - 0.35d) / (0.60d - 0.35d);
            return Mth.lerp(smoothstep(t), 0.68d, 0.42d);
        }
        if (radial < 0.82d) {
            double t = (radial - 0.60d) / (0.82d - 0.60d);
            return Mth.lerp(smoothstep(t), 0.42d, 0.16d);
        }
        double t = (radial - 0.82d) / (1.0d - 0.82d);
        return Mth.lerp(smoothstep(t), 0.16d, 0.025d);
    }

    private static int chooseColor(long seed, int x, int z, double radial) {
        double colorNoise = (valueNoise(seed ^ COLOR_SALT, x / 9.0d, z / 9.0d) + 1.0d) * 0.5d;
        int[] colors;
        if (radial < 0.35d) {
            // Sulfur-adjacent mats
            colors = new int[]{2, 3, 4, 5, 6, 7, 8};
        }
        else if (radial < 0.65d) {
            // Main diffuse-flow region
            colors = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 9, 10};
        }
        else {
            // Outer mats
            colors = new int[]{0, 1, 5, 9, 10, 11, 12, 13, 14, 15};
        }
        int index = Math.min((int) (colorNoise * colors.length), colors.length - 1);
        return colors[index];
    }

    private static boolean isSuitableMatFloor(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MUD)
                || state.is(Blocks.BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.STONE);
    }

    private static List<Center> collectCenters(long seed, int minX, int minZ) {
        List<Center> centers = new ArrayList<>();

        int minCellX = Math.floorDiv(minX, CELL_SIZE) - 3;
        int maxCellX = Math.floorDiv(minX + 15, CELL_SIZE) + 3;
        int minCellZ = Math.floorDiv(minZ, CELL_SIZE) - 3;
        int maxCellZ = Math.floorDiv(minZ + 15, CELL_SIZE) + 3;

        for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
            for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
                Center candidate = centerForCell(seed, cellX, cellZ);
                if (isAcceptedCenter(seed, candidate)) {
                    centers.add(candidate);
                }
            }
        }

        return centers;
    }

    private static boolean isAcceptedCenter(long seed, Center candidate) {
        long candidatePriority = hash(seed ^ (CENTER_SALT + 2L), candidate.cellX(), candidate.cellZ());
        long minDistanceSquared = (long) MIN_CENTER_DISTANCE * MIN_CENTER_DISTANCE;
        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                if (offsetX == 0 && offsetZ == 0) {
                    continue;
                }
                Center other = centerForCell(seed, candidate.cellX() + offsetX, candidate.cellZ() + offsetZ);

                long dx = (long) candidate.x() - other.x();
                long dz = (long) candidate.z() - other.z();
                if (dx * dx + dz * dz >= minDistanceSquared) {
                    continue;
                }

                long otherPriority = hash(seed ^ (CENTER_SALT + 2L), other.cellX(), other.cellZ());
                if (Long.compareUnsigned(otherPriority, candidatePriority) < 0) {
                    return false;
                }
            }
        }

        return true;
    }

    private static Center centerForCell(long seed, int cellX, int cellZ) {
        int offsetX = (int) Math.floorMod(hash(seed ^ CENTER_SALT, cellX, cellZ), (long) CELL_SIZE);
        int offsetZ = (int) Math.floorMod(hash(seed ^ (CENTER_SALT + 1L), cellX, cellZ), (long) CELL_SIZE);

        int x = cellX * CELL_SIZE + offsetX;
        int z = cellZ * CELL_SIZE + offsetZ;
        return new Center(cellX, cellZ, x, z);
    }

    private static CenterPair nearestTwoCenters(List<Center> centers, int x, int z) {
        Center nearest = null;
        Center second = null;
        double nearestDistanceSquared = Double.POSITIVE_INFINITY;
        double secondDistanceSquared = Double.POSITIVE_INFINITY;

        for (Center center : centers) {
            double dx = (double) x - center.x();
            double dz = (double) z - center.z();
            double distanceSquared = dx * dx + dz * dz;

            if (distanceSquared < nearestDistanceSquared) {
                second = nearest;
                secondDistanceSquared = nearestDistanceSquared;
                nearest = center;
                nearestDistanceSquared = distanceSquared;
            }
            else if (distanceSquared < secondDistanceSquared) {
                second = center;
                secondDistanceSquared = distanceSquared;
            }
        }

        if (nearest == null || second == null) {
            return null;
        }
        return new CenterPair(nearest, second, Math.sqrt(nearestDistanceSquared), Math.sqrt(secondDistanceSquared));
    }

    private static double valueNoise(long seed, double x, double z) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);

        double tx = fade(x - x0);
        double tz = fade(z - z0);

        double a = hashUnit(seed, x0, z0) * 2.0 - 1.0;
        double b = hashUnit(seed, x0 + 1, z0) * 2.0 - 1.0;
        double c = hashUnit(seed, x0, z0 + 1) * 2.0 - 1.0;
        double d = hashUnit(seed, x0 + 1, z0 + 1) * 2.0 - 1.0;

        double top = Mth.lerp(tx, a, b);
        double bottom = Mth.lerp(tx, c, d);
        return Mth.lerp(tz, top, bottom);
    }

    private static double smoothstep(double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        return t * t * (3.0d - 2.0d * t);
    }

    private static double fade(double t) {
        return t * t * (3.0d - 2.0d * t);
    }

    private record Center(int cellX, int cellZ, int x, int z) {}

    private record CenterPair(Center nearest, Center second, double nearestDist, double secondDist) {}

    // ------------------- A bunch of hashing tricks -------------------
    private static double hashUnit(long seed, int x, int z) {
        return (hash(seed, x, z) >>> 11) * 0x1.0p-53;
    }

    private static long hash(long seed, int x, int z) {
        long h = seed ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL);
        return mix64(h);
    }

    private static long mix64(long h) {
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return h ^ (h >>> 31);
    }
}
