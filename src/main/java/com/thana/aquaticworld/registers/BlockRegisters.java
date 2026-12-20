package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.block.VentMouthBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BlockRegisters {

    // TODO: add sulfur deposit texture

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AquaticWorld.MODID);

    public static final DeferredBlock<VentMouthBlock> VENT_MOUTH = BLOCKS.registerBlock("vent_mouth", VentMouthBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(2.0f, 6.0f).sound(SoundType.BASALT));
    public static final DeferredBlock<Block> SULFUR_DEPOSIT = BLOCKS.registerBlock("sulfur_deposit", Block::new, properties -> properties.mapColor(MapColor.COLOR_YELLOW).strength(1.5f).sound(SoundType.STONE));
}
