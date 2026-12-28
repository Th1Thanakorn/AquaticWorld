package com.thana.aquaticworld.registers;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.worldgen.features.MicrobialMatFeature;
import com.thana.aquaticworld.worldgen.features.VentFloorPatternFeature;
import com.thana.aquaticworld.worldgen.features.VentSiteOverlayFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class WorldGenRegisters {

    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE_TYPES = DeferredRegister.create(Registries.FEATURE_TYPE, AquaticWorld.MODID);

    public static final Supplier<MapCodec<? extends Feature>> VENT_FLOOR_PATTERN = FEATURE_TYPES.register("vent_floor_pattern", () -> VentFloorPatternFeature.CODEC);
    public static final Supplier<MapCodec<? extends Feature>> MICROBIAL_MAT = FEATURE_TYPES.register("microbial_mat", () -> MicrobialMatFeature.CODEC);
    public static final Supplier<MapCodec<? extends Feature>> VENT_SITE_OVERLAY = FEATURE_TYPES.register("vent_site_overlay", () -> VentSiteOverlayFeature.CODEC);
}
