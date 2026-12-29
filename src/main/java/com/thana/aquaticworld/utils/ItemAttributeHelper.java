package com.thana.aquaticworld.utils;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public record ItemAttributeHelper(String modid) {

    public ItemAttributeModifiers addSingleton(Holder<Attribute> attribute, String attributeId, double value, EquipmentSlotGroup group) {
        return ItemAttributeModifiers.builder().add(attribute, new AttributeModifier(
                Identifier.fromNamespaceAndPath(modid, attributeId), value, AttributeModifier.Operation.ADD_VALUE
        ), group).build();
    }
}
