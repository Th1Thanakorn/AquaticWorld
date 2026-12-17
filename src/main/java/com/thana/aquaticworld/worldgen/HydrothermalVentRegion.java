package com.thana.aquaticworld.worldgen;

import com.mojang.datafixers.util.Pair;
import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

import java.util.function.Consumer;

public class HydrothermalVentRegion extends Region {

    private static final ResourceKey<Biome> HYDROTHERMAL_VENT_FIELDS = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields"));

    public HydrothermalVentRegion() {
        super(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, "hydrothermal_vent_fields_region"), RegionType.OVERWORLD, 2);
    }

    @Override
    public void addBiomes(Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        this.addModifiedVanillaOverworldBiomes(mapper, builder -> {
            builder.replaceBiome(Biomes.DEEP_OCEAN, HYDROTHERMAL_VENT_FIELDS);
        });
    }
}
