package com.protoano.granules.nymph;

import com.protoano.granules.obsidian.ObsidianContent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

public final class EndernymphFood {
    private static final Map<RecipeManager, EndernymphFood> CACHE = new WeakHashMap<>();
    private static final TagKey<Item> REJECTED = TagKey.create(Registries.ITEM, ObsidianContent.id("endernymph_rejected"));
    private static final TagKey<Item> NATURAL = TagKey.create(Registries.ITEM, ObsidianContent.id("endernymph_natural"));
    private static final int[] EXPERIENCE = {1, 3, 7, 15, 30, 60};
    private final Map<Item, List<RecipeFood>> recipes = new HashMap<>();
    private final Map<Item, Integer> tiers = new HashMap<>();
    private final Set<Item> rejected = new HashSet<>();

    private EndernymphFood(ServerLevel level) {
        for (Item item : BuiltInRegistries.ITEM) {
            this.tiers.put(item, baseTier(item));
            if (item.builtInRegistryHolder().is(REJECTED) || item instanceof SpawnEggItem) {
                this.rejected.add(item);
            }
        }
        var context = SlotDisplayContext.fromLevel(level);
        for (var holder : level.getServer().getRecipeManager().getRecipes()) {
            var recipe = holder.value();
            var placement = recipe.placementInfo();
            if (recipe.isSpecial() || placement.isImpossibleToPlace()) {
                continue;
            }
            List<List<Item>> ingredients = new ArrayList<>();
            for (int slot : placement.slotsToIngredientIndex()) {
                if (slot >= 0) {
                    ingredients.add(placement.ingredients().get(slot).items().map(value -> value.value()).toList());
                }
            }
            if (ingredients.isEmpty() || ingredients.stream().anyMatch(List::isEmpty)) {
                continue;
            }
            for (var display : recipe.display()) {
                for (ItemStack result : display.result().resolveForStacks(context)) {
                    if (!result.isEmpty()) {
                        this.recipes.computeIfAbsent(result.getItem(), item -> new ArrayList<>())
                            .add(new RecipeFood(List.copyOf(ingredients), result.getCount(), recipe instanceof CraftingRecipe, holder.id().identifier().toString()));
                    }
                }
            }
        }
        boolean changed;
        do {
            changed = false;
            for (var entry : this.recipes.entrySet()) {
                if (!this.rejected.contains(entry.getKey()) && entry.getValue().stream().anyMatch(recipe ->
                    recipe.ingredients().stream().flatMap(List::stream).anyMatch(this.rejected::contains))) {
                    changed |= this.rejected.add(entry.getKey());
                }
            }
        } while (changed);
        for (Item item : this.recipes.keySet()) {
            if (!fixedTier(item)) {
                this.tiers.put(item, 5);
            }
        }
        for (int pass = 0; pass < 6; pass++) {
            Map<Item, Integer> next = new HashMap<>(this.tiers);
            for (var entry : this.recipes.entrySet()) {
                if (fixedTier(entry.getKey())) {
                    continue;
                }
                int complexity = entry.getValue().stream().mapToInt(this::complexity).min().orElse(0);
                next.put(entry.getKey(), Math.max(baseTier(entry.getKey()), complexity));
            }
            this.tiers.clear();
            this.tiers.putAll(next);
        }
    }

    public static synchronized EndernymphFood forLevel(ServerLevel level) {
        return CACHE.computeIfAbsent(level.getServer().getRecipeManager(), manager -> new EndernymphFood(level));
    }

    private static boolean fixedTier(Item item) {
        if (item.builtInRegistryHolder().is(NATURAL)) {
            return true;
        }
        for (int tier = 1; tier <= 5; tier++) {
            if (item.builtInRegistryHolder().is(TagKey.create(Registries.ITEM, ObsidianContent.id("endernymph_tier_" + tier)))) {
                return true;
            }
        }
        return false;
    }

    private static int baseTier(Item item) {
        int tier = switch (item.getDefaultInstance().getRarity()) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 3;
            case EPIC -> 4;
        };
        for (int candidate = 1; candidate <= 5; candidate++) {
            if (item.builtInRegistryHolder().is(TagKey.create(Registries.ITEM, ObsidianContent.id("endernymph_tier_" + candidate)))) {
                tier = Math.max(tier, candidate);
            }
        }
        return tier;
    }

    private int complexity(RecipeFood recipe) {
        int hardest = 0;
        for (List<Item> choices : recipe.ingredients()) {
            int easiest = choices.stream().mapToInt(item -> this.tiers.getOrDefault(item, 0)).min().orElse(0);
            hardest = Math.max(hardest, easiest);
        }
        return Math.min(5, hardest + 1);
    }

    public boolean rejects(ItemStack stack) {
        var container = stack.get(DataComponents.CONTAINER);
        var bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        return this.rejected.contains(stack.getItem()) || (container != null && container.nonEmptyItems().iterator().hasNext())
            || (bundle != null && !bundle.isEmpty()) || stack.has(DataComponents.BLOCK_ENTITY_DATA);
    }

    public int experience(ItemStack stack) {
        return EXPERIENCE[this.tier(stack)];
    }

    public int cooldown(ItemStack stack, RandomSource random) {
        double exponent = 2.5 - this.tier(stack) * 0.4;
        return 3600 + (int) Math.round(8400 * Math.pow(random.nextDouble(), exponent));
    }

    private int tier(ItemStack stack) {
        int tier = this.tiers.getOrDefault(stack.getItem(), 0);
        var potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion != null) {
            tier = Math.max(tier, potion.hasEffects() ? 2 : 1);
            if (potion.potion().isPresent()) {
                String name = potion.potion().get().unwrapKey().map(key -> key.identifier().getPath()).orElse("");
                if (name.startsWith("strong_") || name.startsWith("long_")) {
                    tier = Math.max(tier, 3);
                }
            }
            if (stack.is(Items.SPLASH_POTION)) {
                tier++;
            } else if (stack.is(Items.LINGERING_POTION)) {
                tier += 2;
            }
        }
        if (stack.isEnchanted()) {
            tier++;
        }
        return Math.clamp(tier, 0, 5);
    }

    public List<ItemStack> recover(ItemStack consumed, RandomSource random) {
        RecipeFood recipe = this.recipes.getOrDefault(consumed.getItem(), List.of()).stream()
            .filter(candidate -> candidate.ingredients().stream().flatMap(List::stream).noneMatch(ingredient ->
                ingredient == consumed.getItem() || this.usesIngredient(ingredient, consumed.getItem(), new HashSet<>())))
            .min(Comparator.comparingInt(this::complexity).thenComparing(RecipeFood::id)).orElse(null);
        if (recipe == null || !recipe.crafting()) {
            return List.of();
        }
        List<ItemStack> recovered = new ArrayList<>();
        int attempts = Math.min(2, recipe.ingredients().size());
        double chance = 0.25 * Math.min(1.0, 3.0 / recipe.outputCount());
        for (int attempt = 0; attempt < attempts; attempt++) {
            if (random.nextDouble() >= chance) {
                continue;
            }
            List<Item> choices = recipe.ingredients().get(random.nextInt(recipe.ingredients().size()));
            Item ingredient = choices.get(random.nextInt(choices.size()));
            if (ingredient == Items.IRON_INGOT) {
                ingredient = Items.RAW_IRON;
            } else if (ingredient == Items.COPPER_INGOT) {
                ingredient = Items.RAW_COPPER;
            } else if (ingredient == Items.GOLD_INGOT) {
                ingredient = Items.RAW_GOLD;
            }
            ItemStack stack = new ItemStack(ingredient);
            if (ingredient != consumed.getItem() && !this.rejects(stack) && ingredient.getCraftingRemainder() == null) {
                recovered.add(stack);
            }
        }
        return recovered;
    }

    private boolean usesIngredient(Item output, Item ingredient, Set<Item> visited) {
        if (!visited.add(output)) {
            return false;
        }
        for (RecipeFood recipe : this.recipes.getOrDefault(output, List.of())) {
            if (!recipe.crafting()) {
                continue;
            }
            for (List<Item> choices : recipe.ingredients()) {
                for (Item choice : choices) {
                    if (choice == ingredient || this.usesIngredient(choice, ingredient, visited)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private record RecipeFood(List<List<Item>> ingredients, int outputCount, boolean crafting, String id) {
    }
}
