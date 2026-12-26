package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SoundRegisters {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, AquaticWorld.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_AMBIENT = register("entity.seal.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_BABY_AMBIENT = register("entity.seal.baby_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_HURT = register("entity.seal.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_DEATH = register("entity.seal.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_SWIM = register("entity.seal.swim");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_LOOP = register("ambient.hydrothermal_vent_fields.loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_ADDITIONS = register("ambient.hydrothermal_vent_fields.additions");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_MOOD = register("ambient.hydrothermal_vent_fields.mood");
    public static final DeferredHolder<SoundEvent, SoundEvent> SULFUR_VENT_CRAB_AMBIENT = register("entity.sulfur_vent_crab.ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SULFUR_VENT_CRAB_HURT = register("entity.sulfur_vent_crab.hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SULFUR_VENT_CRAB_DEATH = register("entity.sulfur_vent_crab.death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SULFUR_VENT_CRAB_ATTACK = register("entity.sulfur_vent_crab.attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> SULFUR_VENT_CRAB_SWIM = register("entity.sulfur_vent_crab.swim");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, name)));
    }
}
