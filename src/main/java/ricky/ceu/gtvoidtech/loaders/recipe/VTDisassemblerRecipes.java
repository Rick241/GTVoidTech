package ricky.ceu.gtvoidtech.loaders.recipe;

import java.util.*;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraftforge.oredict.OreDictionary;

import gregtech.api.GTValues;
import gregtech.api.recipes.Recipe;
import gregtech.api.recipes.RecipeMaps;
import gregtech.api.recipes.builders.SimpleRecipeBuilder;
import gregtech.api.recipes.ingredients.GTRecipeInput;

import ricky.ceu.gtvoidtech.api.recipes.VTRecipeMaps;

public class VTDisassemblerRecipes {

    public static void init() {
        Set<String> processedOutputs = new HashSet<>();

        // 1. Инвертируем рецепты Сборщика (Assembler)
        for (Recipe recipe : RecipeMaps.ASSEMBLER_RECIPES.getRecipeList()) {
            if (recipe.getOutputs().size() != 1 || !recipe.getFluidOutputs().isEmpty()) {
                continue;
            }

            ItemStack output = recipe.getOutputs().get(0);
            if (output.isEmpty() || output.getCount() != 1) {
                continue;
            }

            String key = getStackKey(output);
            if (!processedOutputs.add(key)) {
                continue;
            }

            List<ItemStack> returnItems = new ArrayList<>();
            for (GTRecipeInput input : recipe.getInputs()) {
                if (input.isNonConsumable()) continue; // Пропускаем программируемые схемы (IntCircuit)
                ItemStack[] stacks = input.getInputStacks();
                if (stacks != null && stacks.length > 0 && !stacks[0].isEmpty()) {
                    ItemStack copy = stacks[0].copy();
                    copy.setCount(input.getAmount());
                    returnItems.add(copy);
                }
                if (returnItems.size() >= 9) break;
            }

            if (!returnItems.isEmpty()) {
                registerDisassembly(output, returnItems, Math.max(20, recipe.getDuration() / 2),
                        Math.max(4, recipe.getEUt()));
            }
        }

        // 2. Инвертируем рецепты Верстака (Crafting Table)
        for (IRecipe craftingRecipe : CraftingManager.REGISTRY) {
            ItemStack output = craftingRecipe.getRecipeOutput();
            if (output.isEmpty() || output.getCount() != 1) {
                continue;
            }

            String key = getStackKey(output);
            if (!processedOutputs.add(key)) {
                continue;
            }

            Map<String, ItemStack> groupedOutputs = new LinkedHashMap<>();

            for (Ingredient ingredient : craftingRecipe.getIngredients()) {
                ItemStack[] matching = ingredient.getMatchingStacks();
                if (matching == null || matching.length == 0) continue;

                ItemStack sample = matching[0];
                if (sample.isEmpty()) continue;

                if (!sample.getItem().getToolClasses(sample).isEmpty() || sample.isItemStackDamageable() ||
                        sample.getItem().hasContainerItem(sample)) {
                    continue;
                }

                ItemStack cleanStack = sample.copy();
                cleanStack.setCount(1);
                if (cleanStack.getMetadata() == OreDictionary.WILDCARD_VALUE) {
                    cleanStack.setItemDamage(0);
                }

                String itemKey = getStackKey(cleanStack);
                ItemStack existing = groupedOutputs.get(itemKey);
                if (existing != null) {
                    existing.grow(1);
                } else if (groupedOutputs.size() < 9) {
                    groupedOutputs.put(itemKey, cleanStack);
                }
            }

            // Не создаём бесполезные рецепты разбора из 1 в 1 (например, блок -> 1 предмет)
            if (groupedOutputs.size() > 1 ||
                    (groupedOutputs.size() == 1 && groupedOutputs.values().iterator().next().getCount() > 1)) {
                registerDisassembly(output, new ArrayList<>(groupedOutputs.values()), 100, GTValues.VA[GTValues.LV]);
            }
        }
    }

    private static void registerDisassembly(ItemStack input, List<ItemStack> outputs, int duration, int eut) {
        SimpleRecipeBuilder builder = VTRecipeMaps.DISASSEMBLER_RECIPES.recipeBuilder()
                .inputs(input.copy())
                .duration(duration)
                .EUt(eut);

        for (ItemStack out : outputs) {
            // Как на вашем скриншоте (без шансов или с 100% возвратом по тирам)
            builder.outputs(out);
        }

        builder.buildAndRegister();
    }

    private static String getStackKey(ItemStack stack) {
        return stack.getItem().getRegistryName() + "@" + stack.getMetadata();
    }
}
