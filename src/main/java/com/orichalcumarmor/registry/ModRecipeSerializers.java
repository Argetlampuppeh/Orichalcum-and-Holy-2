package com.orichalcumarmor.registry;

import com.orichalcumarmor.OrichalcumMod;
import com.orichalcumarmor.recipe.PureGoldRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, OrichalcumMod.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<PureGoldRecipe>> PURE_GOLD_FORGING =
            RECIPE_SERIALIZERS.register("pure_gold_forging",
                    () -> new SimpleCraftingRecipeSerializer<>(PureGoldRecipe::new));
}
