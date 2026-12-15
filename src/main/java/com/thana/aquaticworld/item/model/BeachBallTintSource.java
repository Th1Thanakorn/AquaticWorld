package com.thana.aquaticworld.item.model;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.registers.DataComponentRegisters;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record BeachBallTintSource(boolean primary) implements ItemTintSource {

    public static final MapCodec<BeachBallTintSource> MAP_CODEC = Codec.BOOL.fieldOf("primary").xmap(BeachBallTintSource::new, BeachBallTintSource::primary);

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity) {
        DyeColor dyeColor = itemStack.getOrDefault(primary ? DataComponentRegisters.PRIMARY_COLOR.get() : DataComponentRegisters.SECONDARY_COLOR.get(), DyeColor.WHITE);
        return ARGB.opaque(dyeColor.getTextureDiffuseColor());
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return MAP_CODEC;
    }
}
