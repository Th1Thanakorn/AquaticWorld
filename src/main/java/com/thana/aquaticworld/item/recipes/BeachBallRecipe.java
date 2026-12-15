package com.thana.aquaticworld.item.recipes;

import com.mojang.serialization.MapCodec;
import com.thana.aquaticworld.registers.DataComponentRegisters;
import com.thana.aquaticworld.registers.ItemRegisters;
import com.thana.aquaticworld.registers.RecipeRegisters;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class BeachBallRecipe extends CustomRecipe {

    private static final BeachBallRecipe INSTANCE = new BeachBallRecipe();
    public static final MapCodec<BeachBallRecipe> CODEC = MapCodec.unit(INSTANCE);
    public static final StreamCodec<RegistryFriendlyByteBuf, BeachBallRecipe> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    public static final RecipeSerializer<BeachBallRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private record Match(DyeColor primaryColor, DyeColor secondaryColor) {}

    @Override
    public boolean matches(CraftingInput craftingInput, Level level) {
        return this.getMatch(craftingInput) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput craftingInput) {
        Match match = this.getMatch(craftingInput);
        if (match == null) return ItemStack.EMPTY;

        ItemStack result = new ItemStack(ItemRegisters.BEACH_BALL.get());
        result.set(DataComponentRegisters.PRIMARY_COLOR.get(), match.primaryColor());
        result.set(DataComponentRegisters.SECONDARY_COLOR.get(), match.secondaryColor());

        return result;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return RecipeRegisters.BEACH_BALL.get();
    }

    private Match getMatch(CraftingInput craftingInput) {
        if (craftingInput.width() < 2 || craftingInput.height() < 2 || craftingInput.ingredientCount() != 3) {
            return null;
        }
        for (int i = 0; i <= craftingInput.width() - 2; i++) {
            for (int j = 0; j <= craftingInput.height() - 2; j++) {
                ItemStack ball = craftingInput.getItem(i, j);
                ItemStack primaryDye = craftingInput.getItem(i + 1, j);
                ItemStack secondaryDye = craftingInput.getItem(i, j + 1);

                if (!ball.is(ItemRegisters.RUBBER_BALL.get()) && !ball.is(ItemRegisters.BEACH_BALL.get())) {
                    continue;
                }
                DyeColor primaryColor = DyeColor.getColor(primaryDye);
                DyeColor secondaryColor = DyeColor.getColor(secondaryDye);
                if (primaryColor == null || secondaryColor == null) {
                    continue;
                }
                return new Match(primaryColor, secondaryColor);
            }
        }
        return null;
    }
}
