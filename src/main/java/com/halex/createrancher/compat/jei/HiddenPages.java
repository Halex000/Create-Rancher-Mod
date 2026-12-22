package com.halex.createrancher.compat.jei;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import com.halex.createrancher.compat.VersionCompat;
import com.halex.createrancher.feature.Hidden;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;

import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

// Hides the pages JEI and Create make for the items and fluids of turned off features
public class HiddenPages {

    private static final Set<ResourceLocation> MADE_BY_CREATE = Set.of(Create.asResource("spout_filling"),
            Create.asResource("draining"), Create.asResource("automatic_brewing"));

    public static void hide(IRecipeManager manager) {
        if (Minecraft.getInstance().level == null)
            return;
        RegistryAccess access = Minecraft.getInstance().level.registryAccess();
        hide(manager, RecipeTypes.CRAFTING, holder -> makesHidden(holder.value(), access));
        hide(manager, RecipeTypes.BREWING, recipe -> Hidden.item(recipe.getPotionOutput()));
        manager.createRecipeCategoryLookup()
                .get()
                .filter(category -> MADE_BY_CREATE.contains(category.getRecipeType()
                        .getUid()))
                .forEach(category -> hide(manager, category.getRecipeType(), HiddenPages::usesHidden));
    }

    private static <T> void hide(IRecipeManager manager, RecipeType<T> type, Predicate<? super T> hidden) {
        List<T> pages = manager.createRecipeLookup(type)
                .get()
                .filter(hidden)
                .toList();
        if (!pages.isEmpty())
            manager.hideRecipes(type, pages);
    }

    // Whether a crafting recipe makes something hidden. Some mods' recipes can't say what they make.
    private static boolean makesHidden(CraftingRecipe recipe, RegistryAccess access) {
        try {
            return Hidden.item(recipe.getResultItem(access));
        } catch (RuntimeException e) {
            return false;
        }
    }

    // Whether a Create recipe makes or needs something hidden
    private static boolean usesHidden(Object page) {
        if (!(page instanceof RecipeHolder<?> holder) || !(holder.value() instanceof ProcessingRecipe<?, ?> recipe))
            return false;
        return recipe.getRollableResultsAsItemStacks()
                .stream()
                .anyMatch(Hidden::item) || recipe.getFluidResults()
                .stream()
                .anyMatch(Hidden::fluid) || recipe.getIngredients()
                .stream()
                .map(Ingredient::getItems)
                .anyMatch(HiddenPages::allHidden) || VersionCompat.fluidIngredients(recipe)
                .stream()
                .anyMatch(fluids -> !fluids.isEmpty() && fluids.stream()
                        .allMatch(Hidden::fluid));
    }

    private static boolean allHidden(ItemStack[] stacks) {
        return stacks.length > 0 && Arrays.stream(stacks)
                .allMatch(Hidden::item);
    }
}
