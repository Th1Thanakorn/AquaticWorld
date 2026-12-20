package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.ai.sensing.SulfurDepositSensor;
import com.thana.aquaticworld.entity.ai.sensing.UpdraftSensor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

public class BrainRegisters {

    public static final DeferredRegister<MemoryModuleType<?>> MEMORY_MODULES = DeferredRegister.create(Registries.MEMORY_MODULE_TYPE, AquaticWorld.MODID);
    public static final DeferredRegister<SensorType<?>> SENSOR_TYPES = DeferredRegister.create(Registries.SENSOR_TYPE, AquaticWorld.MODID);

    // Memories
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<BlockPos>> NEAREST_SULFUR_DEPOSIT = MEMORY_MODULES.register("nearest_sulfur_deposit", () -> new MemoryModuleType<>(Optional.empty()));
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<Unit>> SULFUR_INSPECT_COOLDOWN = MEMORY_MODULES.register("sulfur_inspect_cooldown", () -> new MemoryModuleType<>(Optional.empty()));
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<Unit>> RESTING = MEMORY_MODULES.register("resting", () -> new MemoryModuleType<>(Optional.empty()));
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<Unit>> RESTING_COOLDOWN = MEMORY_MODULES.register("resting_cooldown", () -> new MemoryModuleType<>(Optional.empty()));
    public static final DeferredHolder<MemoryModuleType<?>, MemoryModuleType<BlockPos>> UPDRAFT_COLUMN = MEMORY_MODULES.register("updraft_column", () -> new MemoryModuleType<>(Optional.empty()));

    // Sensors
    public static final DeferredHolder<SensorType<?>, SensorType<SulfurDepositSensor>> SULFUR_DEPOSIT_SENSOR = SENSOR_TYPES.register("sulfur_deposit", () -> new SensorType<>(SulfurDepositSensor::new));
    public static final DeferredHolder<SensorType<?>, SensorType<UpdraftSensor>> UPDRAFT_SENSOR = SENSOR_TYPES.register("updraft", () -> new SensorType<>(UpdraftSensor::new));
}
