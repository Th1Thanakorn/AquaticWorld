package com.thana.aquaticworld.worldgen.features;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.block.MicrobialMatBlock;
import com.thana.aquaticworld.registers.BlockRegisters;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.List;

public class MicrobialMatFeature implements Feature {

    public static final MapCodec<MicrobialMatFeature> CODEC = MapCodec.unit(new MicrobialMatFeature());
    private static final ResourceKey<Biome> VENT_BIOME = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    private static final long PATCH_SALT = 0x398B17E4D2A65C0FL;
    private static final long PLACEMENT_SALT = 0x62D4A9F18B3C750EL;
    private static final long COLOR_SALT = 0x17E5B3C9A46D820FL;

    @Override
    public MapCodec<? extends Feature> codec() {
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

        boolean changed = false;
        for (int x = minX; x < minX + 16; x++) {
            for (int z = minZ; z < minZ + 16; z++) {
                int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
                if (floorY < level.getMinY() || floorY + 1 >= level.getMaxY()) {
                    continue;
                }

                BlockPos floorPos = new BlockPos(x, floorY, z);
                if (!level.getBiome(floorPos).is(VENT_BIOME)) {
                    continue;
                }

                BlockState floorState = level.getBlockState(floorPos);
                if (!isSuitableMatFloor(floorState) || !floorState.isFaceSturdy(level, floorPos, Direction.UP)) {
                    continue;
                }
                if (floorState.is(Blocks.SULFUR) || floorState.is(Blocks.MAGMA_BLOCK)) {
                    continue;
                }
                BlockPos matPos = floorPos.above();
                if (!level.getFluidState(matPos).is(FluidTags.WATER)) {
                    continue;
                }

                VentFieldLayout.VentComplex complex = VentFieldLayout.nearestComplex(complexes, x, z);
                if (complex == null) {
                    continue;
                }

                double radial = VentFieldLayout.radial(seed, complexes, x, z);
                VentFieldLayout.VentSite nearestSite = VentFieldLayout.nearestSite(complex, x, z);
                if (nearestSite == null || VentFieldLayout.distanceToSite(nearestSite, x, z) < 5.0d) {
                    continue;
                }

                double baseDensity = densityAt(radial);
                if (baseDensity <= 0.0d) {
                    continue;
                }

                double coarsePatch = VentFieldLayout.valueNoise(seed ^ PATCH_SALT, x / 6.5d, z / 6.5d);
                double finePatch = VentFieldLayout.valueNoise(seed ^ (PATCH_SALT + 1L), x / 2.2d, z / 2.2d);
                double patchSignal = Mth.clamp(((coarsePatch * 0.75d + finePatch * 0.25d) + 1.0d) * 0.5d, 0.0d, 1.0d);
                double clusterFactor = 0.20d + 0.80d * smoothstep((patchSignal - 0.20d) / 0.65d);
                double placementChance = baseDensity * clusterFactor;
                if (VentFieldLayout.randomUnit(seed ^ PLACEMENT_SALT, x, z) >= placementChance) {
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
        double colorNoise = (VentFieldLayout.valueNoise(seed ^ COLOR_SALT, x / 9.0d, z / 9.0d) + 1.0d) * 0.5d;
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

    private static double smoothstep(double t) {
        t = Mth.clamp(t, 0.0d, 1.0d);
        return t * t * (3.0d - 2.0d * t);
    }
}
