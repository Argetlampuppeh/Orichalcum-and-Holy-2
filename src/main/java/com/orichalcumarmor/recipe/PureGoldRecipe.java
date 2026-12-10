package com.orichalcumarmor.recipe;

import com.orichalcumarmor.OrichalcumConfig;
import com.orichalcumarmor.registry.ModItems;
import com.orichalcumarmor.registry.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import java.util.Map;

public class PureGoldRecipe extends ShapedRecipe {
    public PureGoldRecipe(CraftingBookCategory category) {
        super(
                "",
                category,
                ShapedRecipePattern.of(
                        Map.of('C', Ingredient.of(new ItemStack(ModItems.CONDENSED_GOLD_BLOCK.get(), 64))),
                        "CCC",
                        "CCC",
                        "CCC"
                ),
                new ItemStack(ModItems.PURE_GOLD_BLOCK.get(), 1)
        );
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != 3 || input.height() != 3 || input.size() < 9) {
            return false;
        }
        int requiredPerSlot = OrichalcumConfig.PURE_GOLD_FULL_STACKS.get() ? 64 : 1;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.is(ModItems.CONDENSED_GOLD_BLOCK.get()) || stack.getCount() < requiredPerSlot) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return new ItemStack(ModItems.PURE_GOLD_BLOCK.get(), 1);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.PURE_GOLD_FORGING.get();
    }
}
