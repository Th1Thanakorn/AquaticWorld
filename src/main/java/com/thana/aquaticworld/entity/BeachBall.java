package com.thana.aquaticworld.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BeachBall extends ThrowableItemProjectile {

    public BeachBall(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public BeachBall(Level level, LivingEntity mob, ItemStack itemStack) {
        super(EntityTypes.ENDER_PEARL, mob, level, itemStack);
    }

    @Override
    protected Item getDefaultItem() {
        return null;
    }
}
