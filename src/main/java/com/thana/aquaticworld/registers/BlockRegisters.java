package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.block.VentMouthBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BlockRegisters {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AquaticWorld.MODID);

    public static final DeferredBlock<VentMouthBlock> VENT_MOUTH = BLOCKS.registerBlock("vent_mouth", VentMouthBlock::new, properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(2.0f, 6.0f).sound(SoundType.BASALT));


}
