package com.thana.aquaticworld.utils;

import net.minecraft.world.item.DyeColor;

public class ColorHelper {

    public static int textureARGB(DyeColor color) {
        return 0xff000000 | (color.getTextureDiffuseColor() & 0xffffff);
    }
}
