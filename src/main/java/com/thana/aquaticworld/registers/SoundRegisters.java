package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SoundRegisters {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(Registries.SOUND_EVENT, AquaticWorld.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_AMBIENT = register("seal_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_BABY_AMBIENT = register("seal_baby_ambient");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_HURT = register("seal_hurt");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_DEATH = register("seal_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> SEAL_SWIM = register("seal_swim");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_LOOP = register("ambient.hydrothermal_vent_fields.loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_ADDITIONS = register("ambient.hydrothermal_vent_fields.additions");
    public static final DeferredHolder<SoundEvent, SoundEvent> VENT_FIELD_MOOD = register("ambient.hydrothermal_vent_fields.mood");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(AquaticWorld.MODID, name)));
    }
}
