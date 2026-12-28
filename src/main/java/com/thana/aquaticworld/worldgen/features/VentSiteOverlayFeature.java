package com.thana.aquaticworld.worldgen.features;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.worldgen.features.layout.VentFieldLayout;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.stream.Stream;

// Currently unused (will be implemented later)
public record VentSiteOverlayFeature(HolderSet<PlacedFeature> primaryFeatures, HolderSet<PlacedFeature> secondaryFeatures) implements Feature {

    public static final MapCodec<VentSiteOverlayFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ExtraCodecs.nonEmptyHolderSet(PlacedFeature.LIST_CODEC).fieldOf("primary_features").forGetter(VentSiteOverlayFeature::primaryFeatures),
            ExtraCodecs.nonEmptyHolderSet(PlacedFeature.LIST_CODEC).fieldOf("secondary_features").forGetter(VentSiteOverlayFeature::secondaryFeatures)
    ).apply(instance, VentSiteOverlayFeature::new));

    private static final ResourceKey<Biome> VENT_BIOME = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    private static final long SITE_RANDOM_SALT = 0x5A17D3C94E826B0FL;
    private static final long CHILD_RANDOM_SALT = 0x2C8F6A1D93B745E0L;

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public Stream<Holder<Feature>> getSubFeatures() {
        return Stream.concat(primaryFeatures.stream(), secondaryFeatures.stream()).flatMap(placedFeature -> placedFeature.value().getFeatures());
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource randomSource, BlockPos origin) {
        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        int maxX = minX + 16;
        int maxZ = minZ + 16;
        long seed = level.getSeed();

        List<VentFieldLayout.VentComplex> complexes = VentFieldLayout.collectForChunk(seed, minX, minZ);
        if (complexes.isEmpty()) {
            return false;
        }
        boolean changed = false;

        for (VentFieldLayout.VentComplex complex : complexes) {
            VentFieldLayout.VentSite primarySite = VentFieldLayout.nearestSite(complex, complex.centerX(), complex.centerZ());
            for (VentFieldLayout.VentSite site : complex.sites()) {
                if (site.x() < minX || site.z() < minZ || site.x() >= maxX || site.z() >= maxZ) {
                    continue;
                }

                int floorY = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, site.x(), site.z()) - 1;
                if (floorY < level.getMinY() || floorY >= level.getMaxY()) {
                    continue;
                }

                BlockPos pos = new BlockPos(site.x(), floorY, site.z());
                if (!level.getBiome(pos).is(VENT_BIOME)) {
                    continue;
                }

                BlockState blockState = level.getBlockState(pos);
                if (!blockState.isFaceSturdy(level, pos, Direction.UP) || !level.getFluidState(pos.above()).is(FluidTags.WATER)) {
                    continue;
                }

                BlockPos siteOrigin = pos.above();
                long siteSeed = seed ^ SITE_RANDOM_SALT ^ complex.key() ^ (0x9E3779B97F4A7C15L * (site.index() + 1L));
                HolderSet<PlacedFeature> siteFeatures = site.equals(primarySite) ? this.primaryFeatures : this.secondaryFeatures;
                int childIndex = 0;
                for (Holder<PlacedFeature> child : siteFeatures) {
                    long childSeed = siteSeed ^ CHILD_RANDOM_SALT ^ (0xC2B2AE3D27D4EB4FL * (++childIndex));
                    RandomSource childRandom = VentFieldLayout.randomAt(childSeed, site.x(), site.z());
                    FeaturePlacer placer = new FeaturePlacer(level, chunkGenerator);
                    if (placer.place(child.value(), childRandom, siteOrigin)) {
                        changed = true;
                    }
                }
            }
        }

        return changed;
    }
}
