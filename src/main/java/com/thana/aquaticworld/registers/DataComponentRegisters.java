package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DataComponentRegisters {

    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, AquaticWorld.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DyeColor>> PRIMARY_COLOR = DATA_COMPONENTS.registerComponentType("beach_ball_primary_color", builder -> builder.persistent(DyeColor.CODEC).networkSynchronized(DyeColor.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DyeColor>> SECONDARY_COLOR = DATA_COMPONENTS.registerComponentType("beach_ball_secondary_color", builder -> builder.persistent(DyeColor.CODEC).networkSynchronized(DyeColor.STREAM_CODEC));
}
