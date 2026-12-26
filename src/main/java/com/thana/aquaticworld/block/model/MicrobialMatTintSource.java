package com.thana.aquaticworld.block.model;

import com.thana.aquaticworld.block.MicrobialMatBlock;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Set;

public class MicrobialMatTintSource implements BlockTintSource {

    // AI generated palette
    public static final int[] PALETTE = new int[]{
            0xFFEDE9D8,
            0xFFDDD9B5,
            0xFFD7D078,
            0xFFC8BC45,
            0xFFAFA044,
            0xFFE1C58B,
            0xFFD9A36C,
            0xFFC77B4B,
            0xFFA75E3C,
            0xFFF0E5DF,
            0xFFD7C7C1,
            0xFFD6D6CC,
            0xFFB8C2AE,
            0xFFA0A79A,
            0xFFC5B8A0,
            0xFFE5D8BD
    };

    @Override
    public int color(BlockState blockState) {
        int color = blockState.getValue(MicrobialMatBlock.COLOR);
        return PALETTE[color];
    }

    @Override
    public Set<Property<?>> relevantProperties() {
        return Set.of(MicrobialMatBlock.COLOR);
    }
}
