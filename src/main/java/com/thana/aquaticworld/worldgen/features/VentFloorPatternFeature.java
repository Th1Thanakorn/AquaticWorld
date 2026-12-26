package com.thana.aquaticworld.worldgen.features;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.AquaticWorld;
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
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Generates continuous, irregular hydrothermal floor formations.
public class VentFloorPatternFeature implements Feature {

    public static final MapCodec<VentFloorPatternFeature> CODEC = MapCodec.unit(new VentFloorPatternFeature());

    private static final ResourceKey<Biome> VENT_BIOME = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    // Candidate-center spacing
    private static final int CELL_SIZE = 96;
    private static final int MIN_CENTER_DISTANCE = 62;

    // Formation dimensions and radial blending ranges
    private static final double SULFUR_RADIUS = 5.0d;
    private static final double INNER_MIX_START = 0.48d;
    private static final double INNER_MIX_END = 0.66d;
    private static final double BACKGROUND_BLEND_START = 0.82d;

    // Magma gen
    private static final int MIN_MAGMA = 4;
    private static final int MAX_MAGMA = 10;

    // Random seed offsets
    private static final long CENTER_SALT = 0x4C7A2D19B83E5F61L;
    private static final long MAGMA_SALT = 0x73A91F42D86B5C07L;
    private static final long SHAPE_SALT = 0x1E5D8B37A49C620FL;
    private static final long MATERIAL_SALT = 0x5B3D91E7A62C480FL;
    private static final long AXIS_SALT = 0x2F8C61A5D43B790EL;
    private static final long BLEND_SALT = 0x6A3E9D12B75C408FL;
    private static final long BACKGROUND_SALT = 0x3D7A91E5B42C608FL;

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
        Map<Long, Set<Long>> magmaCache = new HashMap<>();
        boolean changed = false;

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (floorY < level.getMinY() || floorY >= level.getMaxY()) {
                    continue;
                }

                BlockPos pos = new BlockPos(x, floorY, z);
                if (!level.getBiome(pos).is(VENT_BIOME)) continue;

                BlockState current = level.getBlockState(pos);
                if (!isNaturalFloor(current) || !current.isFaceSturdy(level, pos, Direction.UP)) continue;
                if (!level.getFluidState(pos.above()).is(FluidTags.WATER)) continue;

                CenterPair pair = nearestTwoCenters(centers, x, z);
                if (pair == null) continue;

                Center center = pair.nearest();
                int dx = x - center.x();
                int dz = z - center.z();
                double distance = pair.nearestDistance();
                long centerSeed = seed ^ center.key();

                // Voronoi noise
                double radialBase = 2.0d * distance / (distance + pair.secondDistance());
                double radialWarp = valueNoise(seed ^ SHAPE_SALT, x / 22.0d, z / 22.0d) * 0.035d * Mth.sin((float) (Math.PI * radialBase));

                double radial = Mth.clamp(radialBase + radialWarp, 0.0d, 1.0d);
                double coreRadius = SULFUR_RADIUS + valueNoise(centerSeed ^ MATERIAL_SALT, dx / 4.0d, dz / 4.0d) * 1.2d;

                // Sulfur core
                if (distance <= coreRadius) {
                    this.setBlock(level, pos, Blocks.SULFUR.defaultBlockState());
                    changed = true;
                    continue;
                }

                // Magma gen
                Set<Long> magmaPositions = magmaCache.computeIfAbsent(center.key(), _ -> generateMagmaPositions(seed, center));
                if (magmaPositions.contains(packXZ(x, z)) && radial < INNER_MIX_END) {
                    this.setBlock(level, pos, Blocks.MAGMA_BLOCK.defaultBlockState());
                    changed = true;
                    continue;
                }

                double innerT = Mth.clamp(radial / BACKGROUND_BLEND_START, 0.0d, 1.0d);
                double outerT = Mth.clamp((radial - INNER_MIX_START) / (BACKGROUND_BLEND_START - INNER_MIX_START), 0.0d, 1.0d);

                BlockState inner = innerMaterial(seed, x, z, innerT);
                BlockState outer = outerMaterial(seed, x, z, outerT);

                double innerPaletteChance = getInnerPaletteChance(radial);
                double paletteSelection = hashUnit(seed ^ BLEND_SALT, x, z);

                BlockState geological = paletteSelection < innerPaletteChance ? inner : outer;
                double backgroundProbability = smoothstep((radialBase - BACKGROUND_BLEND_START) / (1.0d - BACKGROUND_BLEND_START));
                double backgroundNoise = (valueNoise(seed ^ (BLEND_SALT + 1L), x / 9.0d, z / 9.0d) + 1.0d) * 0.5d;

                BlockState replacement = backgroundNoise < backgroundProbability ? normalFloorMaterial(seed, x, z) : geological;
                this.setBlock(level, pos, replacement);
                changed = true;
            }
        }
        return changed;
    }

    private static double getInnerPaletteChance(double radial) {
        double chance;
        if (radial <= INNER_MIX_START) {
            chance = 1.0d;
        }
        else if (radial <= INNER_MIX_END) {
            double t = smoothstep((radial - INNER_MIX_START) / (INNER_MIX_END - INNER_MIX_START));
            chance = 0.90d + (0.35d - 0.90d) * t;
        }
        else {
            double t = smoothstep((radial - INNER_MIX_END) / (BACKGROUND_BLEND_START - INNER_MIX_END));
            chance = 0.35d + (0.05d - 0.35d) * t;
        }
        return chance;
    }

    private static BlockState innerMaterial(long seed, int x, int z, double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);

        double blackstoneChance = 0.82d * (1.0d - t) * (1.0d - t) + 0.03d;
        double deepslateChance = 0.82d * t * t + 0.03d;
        double basaltChance = 1.0d - blackstoneChance - deepslateChance;
        double selection = hashUnit(seed ^ MATERIAL_SALT, x, z);

        if (selection < blackstoneChance) {
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (selection < blackstoneChance + basaltChance) {
            int axis = (int) Math.floorMod(hash(seed ^ AXIS_SALT, x, z), 3L);
            return Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.values()[axis]);
        }
        return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
    }

    private static BlockState outerMaterial(long seed, int x, int z, double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        double smooth = smoothstep(t);
        double andesiteChance = Mth.lerp((float) smooth, 0.72f, 0.08f);
        double gravelChance = Mth.lerp((float) smooth, 0.06f, 0.62f);
        double stoneChance = 1.0d - andesiteChance - gravelChance;
        double selection = hashUnit(seed ^ (MATERIAL_SALT + 1L), x, z);

        if (selection < andesiteChance) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (selection < andesiteChance + stoneChance) {
            return Blocks.STONE.defaultBlockState();
        }
        return Blocks.GRAVEL.defaultBlockState();
    }

    private static BlockState normalFloorMaterial(long seed, int x, int z) {
        double coarse = valueNoise(seed ^ BACKGROUND_SALT, x / 12.0d, z / 12.0d);
        double fine = valueNoise(seed ^ (BACKGROUND_SALT + 1L), x / 5.0d, z / 5.0d);
        double noise = coarse * 0.75d + fine * 0.25d;

        return noise < 0.0d ? Blocks.GRAVEL.defaultBlockState() : Blocks.STONE.defaultBlockState();
    }

    private static Set<Long> generateMagmaPositions(long seed, Center center) {
        RandomSource random = RandomSource.create(hash(seed ^ MAGMA_SALT, center.cellX(), center.cellZ()));
        int count = MIN_MAGMA + random.nextInt(MAX_MAGMA - MIN_MAGMA + 1);
        Set<Long> positions = new HashSet<>();

        for (int tries = 0; tries < 200 && positions.size() < count; tries++) {
            double angle = random.nextDouble() * Mth.PI * 2.0d;
            double radius = 7.0d + random.nextDouble() * 11.0d;

            int x = center.x() + (int) Math.round(Mth.cos((float) angle) * radius);
            int z = center.z() + (int) Math.round(Mth.sin((float) angle) * radius);

            positions.add(packXZ(x, z));
        }
        return positions;
    }

    private static boolean isNaturalFloor(BlockState state) {
        return state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.MUD)

                // Allow replacing
                || state.is(Blocks.BASALT)
                || state.is(Blocks.BLACKSTONE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.COBBLED_DEEPSLATE)
                || state.is(Blocks.MAGMA_BLOCK)
                || state.is(Blocks.SULFUR);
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
                if (offsetX == 0 && offsetZ == 0) continue;

                Center other = centerForCell(seed, candidate.cellX() + offsetX, candidate.cellZ() + offsetZ);

                long dx = (long) candidate.x() - other.x();
                long dz = (long) candidate.z() - other.z();
                if (dx * dx + dz * dz >= minDistanceSquared) continue;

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

    // Smooth noise
    private static double valueNoise(long seed, double x, double z) {
        int x0 = Mth.floor(x);
        int z0 = Mth.floor(z);
        double tx = fade(x - x0);
        double tz = fade(z - z0);

        double a = hashUnit(seed, x0, z0);
        double b = hashUnit(seed, x0 + 1, z0);
        double c = hashUnit(seed, x0, z0 + 1);
        double d = hashUnit(seed, x0 + 1, z0 + 1);

        a = a * 2.0d - 1.0d;
        b = b * 2.0d - 1.0d;
        c = c * 2.0d - 1.0d;
        d = d * 2.0d - 1.0d;

        double top = Mth.lerp((float) tx, (float) a, (float) b);
        double bottom = Mth.lerp((float) tx, (float) c, (float) d);

        return Mth.lerp((float) tz, (float) top, (float) bottom);
    }

    private static double smoothstep(double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        return t * t * (3.0d - 2.0d * t);
    }

    private record Center(int cellX, int cellZ, int x, int z) {
        long key() {
            return ((long) cellX << 32) ^ (cellZ & 0xFFFFFFFFL);
        }
    }

    private record CenterPair(Center nearest, Center second, double nearestDistance, double secondDistance) {}

    private static double fade(double t) {
        return t * t * (3.0d - 2.0d * t);
    }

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

    private static long packXZ(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }
}
