package com.thana.aquaticworld.item;

import com.thana.aquaticworld.entity.BeachBall;
import com.thana.aquaticworld.registers.DataComponentRegisters;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BeachBallItem extends Item {

    public static final float PROJECTILE_SHOOT_POWER = 1.5f;

    private final DyeColor primaryColor;
    private final DyeColor secondaryColor;

    public BeachBallItem(Properties properties, DyeColor primaryColor, DyeColor secondaryColor) {
        super(properties.component(DataComponentRegisters.PRIMARY_COLOR, primaryColor).component(DataComponentRegisters.SECONDARY_COLOR, secondaryColor));
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.NEUTRAL, 0.5f, 0.4f / (level.getRandom().nextFloat() * 0.4f + 0.8f));
        if (level instanceof ServerLevel serverLevel) {
            DyeColor primary = itemStack.getOrDefault(DataComponentRegisters.PRIMARY_COLOR.get(), DyeColor.WHITE);
            DyeColor secondary = itemStack.getOrDefault(DataComponentRegisters.SECONDARY_COLOR.get(), DyeColor.RED);

            BeachBall ball = new BeachBall(serverLevel, player, primary, secondary);
            ball.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, PROJECTILE_SHOOT_POWER, 1.0f);

            serverLevel.addFreshEntity(ball);
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        itemStack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack itemStack = new ItemStack(this);
        itemStack.set(DataComponentRegisters.PRIMARY_COLOR, this.primaryColor);
        itemStack.set(DataComponentRegisters.SECONDARY_COLOR, this.secondaryColor);
        return itemStack;
    }

    public DyeColor getPrimaryColor() {
        return this.primaryColor;
    }

    public DyeColor getSecondaryColor() {
        return this.secondaryColor;
    }
}
