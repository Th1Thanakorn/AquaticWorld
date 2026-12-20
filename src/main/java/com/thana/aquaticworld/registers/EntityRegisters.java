package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.entity.BeachBall;
import com.thana.aquaticworld.entity.Seal;
import com.thana.aquaticworld.entity.SulfurVentCrab;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EntityRegisters {

    public static final DeferredRegister.Entities ENTITY_TYPES = DeferredRegister.createEntities(AquaticWorld.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<Seal>> SEAL = ENTITY_TYPES.registerEntityType("seal", Seal::new, MobCategory.CREATURE, builder -> builder.sized(0.95f, 0.7f).clientTrackingRange(10));
    public static final DeferredHolder<EntityType<?>, EntityType<BeachBall>> BEACH_BALL = ENTITY_TYPES.registerEntityType("beach_ball", BeachBall::new, MobCategory.MISC, builder -> builder.sized(0.75f, 0.625f).clientTrackingRange(4).updateInterval(1).setShouldReceiveVelocityUpdates(true));
    public static final DeferredHolder<EntityType<?>, EntityType<SulfurVentCrab>> SULFUR_VENT_CRAB = ENTITY_TYPES.registerEntityType("sulfur_vent_crab", SulfurVentCrab::new, MobCategory.WATER_CREATURE, builder -> builder.sized(0.7f, 0.4f).clientTrackingRange(10));

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(SEAL.get(), Seal.createAttributes().build());
        event.put(SULFUR_VENT_CRAB.get(), SulfurVentCrab.createAttributes().build());
    }
}
