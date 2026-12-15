package com.thana.aquaticworld.registers;

import com.thana.aquaticworld.AquaticWorld;
import com.thana.aquaticworld.item.recipes.BeachBallRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class RecipeRegisters {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, AquaticWorld.MODID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BeachBallRecipe>> BEACH_BALL = RECIPE_SERIALIZERS.register("beach_ball", () -> BeachBallRecipe.SERIALIZER);
}
