package com.thana.aquaticworld.worldgen.features;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.worldgen.features.layout.VentFieldLayout;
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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class VentFloorPatternFeature implements Feature {

    public static final MapCodec<VentFloorPatternFeature> CODEC = MapCodec.unit(new VentFloorPatternFeature());
    private static final ResourceKey<Biome> VENT_BIOME = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    private static final double INNER_MIX_START = 0.48d;
    private static final double INNER_MIX_END = 0.66d;
    private static final double BACKGROUND_BLEND_START = 0.82d;

    private static final double MIN_SULFUR_RADIUS = 3.2d;
    private static final double MAX_SULFUR_RADIUS = 4.5d;
    private static final int MIN_MAGMA_PER_SITE = 6;
    private static final int MAX_MAGMA_PER_SITE = 10;

    private static final long CORE_SALT = 0x41C8D2A79E635B0FL;
    private static final long MAGMA_SALT = 0x73A91F42D86B5C07L;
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

        List<VentFieldLayout.VentComplex> complexes = VentFieldLayout.collectForChunk(seed, minX, minZ);
        if (complexes.isEmpty()) {
            return false;
        }

        Map<Long, Set<Long>> magmaCache = new HashMap<>();
        boolean changed = false;

        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (floorY < level.getMinY() || floorY >= level.getMaxY()) {
                    continue;
                }

                BlockPos pos = new BlockPos(x, floorY, z);
                if (!level.getBiome(pos).is(VENT_BIOME)) {
                    continue;
                }

                BlockState current = level.getBlockState(pos);
                if (!isNaturalFloor(current) || !current.isFaceSturdy(level, pos, Direction.UP) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) {
                    continue;
                }

                VentFieldLayout.VentComplex complex = VentFieldLayout.nearestComplex(complexes, x, z);
                if (complex == null) {
                    continue;
                }

                double radial = VentFieldLayout.radial(seed, complexes, x, z);
                VentFieldLayout.VentSite nearestSite = VentFieldLayout.nearestSite(complex, x, z);
                if (nearestSite == null) {
                    continue;
                }

                RandomSource coreRandom = VentFieldLayout.randomAt(seed ^ CORE_SALT ^ nearestSite.index(), nearestSite.x(), nearestSite.z());
                double coreRadius = Mth.lerp(coreRandom.nextDouble(), MIN_SULFUR_RADIUS, MAX_SULFUR_RADIUS);

                if (VentFieldLayout.distanceToSite(nearestSite, x, z) <= coreRadius) {
                    this.setBlock(level, pos, Blocks.SULFUR.defaultBlockState());
                    changed = true;
                    continue;
                }

                // Magma gen
                Set<Long> magmaPositions = magmaCache.computeIfAbsent(complex.key(), _ -> generateMagmaPositions(seed, complex));
                if (magmaPositions.contains(packXZ(x, z))) {
                    this.setBlock(level, pos, Blocks.MAGMA_BLOCK.defaultBlockState());
                    changed = true;
                    continue;
                }

                double innerT = Mth.clamp(radial / BACKGROUND_BLEND_START, 0.0d, 1.0d);
                double outerT = Mth.clamp((radial - INNER_MIX_START) / (BACKGROUND_BLEND_START - INNER_MIX_START), 0.0d, 1.0d);

                BlockState inner = innerMaterial(seed, x, z, innerT);
                BlockState outer = outerMaterial(seed, x, z, outerT);

                double innerPaletteChance = getInnerPaletteChance(radial);
                BlockState geological = VentFieldLayout.randomUnit(seed ^ BLEND_SALT, x, z) < innerPaletteChance ? inner : outer;
                double backgroundProbability = VentFieldLayout.smoothstep((radial - BACKGROUND_BLEND_START) / (1.0d - BACKGROUND_BLEND_START));
                double backgroundNoise = (VentFieldLayout.valueNoise(seed ^ (BLEND_SALT + 1L), x / 9.0d, z / 9.0d) + 1.0d) * 0.5d;

                BlockState replacement = backgroundNoise < backgroundProbability ? normalFloorMaterial(seed, x, z) : geological;
                this.setBlock(level, pos, replacement);
                changed = true;
            }
        }
        return changed;
    }

    private static double getInnerPaletteChance(double radial) {
        double innerPaletteChance;
        if (radial <= INNER_MIX_START) {
            innerPaletteChance = 1.0d;
        }
        else if (radial <= INNER_MIX_END) {
            double t = VentFieldLayout.smoothstep((radial - INNER_MIX_START) / (INNER_MIX_END - INNER_MIX_START));
            innerPaletteChance = 0.90d + (0.35d - 0.90d) * t;
        }
        else {
            double t = VentFieldLayout.smoothstep((radial - INNER_MIX_END) / (BACKGROUND_BLEND_START - INNER_MIX_END));
            innerPaletteChance = 0.35d + (0.05d - 0.35d) * t;
        }
        return innerPaletteChance;
    }

    private static BlockState innerMaterial(long seed, int x, int z, double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);

        double blackstoneChance = 0.82d * (1.0d - t) * (1.0d - t) + 0.03d;
        double deepslateChance = 0.82d * t * t + 0.03d;
        double basaltChance = 1.0d - blackstoneChance - deepslateChance;
        double selection = VentFieldLayout.randomUnit(seed ^ MATERIAL_SALT, x, z);
        if (selection < blackstoneChance) {
            return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (selection < blackstoneChance + basaltChance) {
            int axis = VentFieldLayout.randomAt(seed ^ AXIS_SALT, x, z).nextInt(3);
            return Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.values()[axis]);
        }
        return Blocks.COBBLED_DEEPSLATE.defaultBlockState();
    }

    private static BlockState outerMaterial(long seed, int x, int z, double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        double smooth = VentFieldLayout.smoothstep(t);

        double andesiteChance = Mth.lerp((float) smooth, 0.72f, 0.08f);
        double gravelChance = Mth.lerp((float) smooth, 0.06f, 0.62f);
        double stoneChance = 1.0d - andesiteChance - gravelChance;

        double selection = VentFieldLayout.randomUnit(seed ^ (MATERIAL_SALT + 1L), x, z);

        if (selection < andesiteChance) {
            return Blocks.ANDESITE.defaultBlockState();
        }
        if (selection < andesiteChance + stoneChance) {
            return Blocks.STONE.defaultBlockState();
        }
        return Blocks.GRAVEL.defaultBlockState();
    }

    private static BlockState normalFloorMaterial(long seed, int x, int z) {
        double coarse = VentFieldLayout.valueNoise(seed ^ BACKGROUND_SALT, x / 12.0d, z / 12.0d);
        double fine = VentFieldLayout.valueNoise(seed ^ (BACKGROUND_SALT + 1L), x / 5.0d, z / 5.0d);
        double noise = coarse * 0.75d + fine * 0.25d;
        return noise < 0.0d ? Blocks.GRAVEL.defaultBlockState() : Blocks.STONE.defaultBlockState();
    }

    private static Set<Long> generateMagmaPositions(long seed, VentFieldLayout.VentComplex complex) {
        Set<Long> positions = new HashSet<>();

        for (VentFieldLayout.VentSite site : complex.sites()) {
            RandomSource random = VentFieldLayout.randomAt(seed ^ MAGMA_SALT ^ site.index(), site.x(), site.z());
            int count = MIN_MAGMA_PER_SITE + random.nextInt(MAX_MAGMA_PER_SITE - MIN_MAGMA_PER_SITE + 1);

            for (int tries = 0; tries < 80 && count > 0; tries++) {
                double angle = random.nextDouble() * Mth.PI * 2.0d;
                double radius = 2.0d + random.nextDouble() * 3.5d;

                int x = site.x() + (int) Math.round(Mth.cos((float) angle) * radius);
                int z = site.z() + (int) Math.round(Mth.sin((float) angle) * radius);
                if (positions.add(packXZ(x, z))) {
                    count--;
                }
            }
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

    private static long packXZ(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }
}
