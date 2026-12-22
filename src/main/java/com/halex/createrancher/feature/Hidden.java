package com.halex.createrancher.feature;

import java.util.stream.Stream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import com.halex.createrancher.CreateRancher;
import com.halex.createrancher.content.joist.JoistItem;
import com.halex.createrancher.index.BlockRegistry;
import com.halex.createrancher.index.FluidRegistry;
import com.halex.createrancher.index.ItemRegistry;
import com.halex.createrancher.index.PotionRegistry;
import com.tterrag.registrate.util.entry.FluidEntry;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

// Which items and fluids stay out of JEI and the creative menu while their feature is off
public final class Hidden {

    private static final ResourceKey<Enchantment> TREASURE_HUNTER = ResourceKey.create(Registries.ENCHANTMENT,
            CreateRancher.asResource("treasure_hunter"));
    @Nullable
    private static Map<Item, List<Feature>> items;
    @Nullable
    private static Map<Fluid, List<Feature>> fluids;

    private Hidden() {
    }

    // Whether an item should be hidden
    public static boolean item(ItemStack stack) {
        Item item = stack.getItem();
        if (item == ItemRegistry.ITEM_GRATE.get())
            return !Feature.GRATE_GRILLS.enabled() && !Feature.GRATE_BELTS.enabled();
        if (item instanceof JoistItem)
            return !Feature.JOISTS.enabled() || !Feature.STAINED_WOOD.enabled() && BuiltInRegistries.ITEM.getKey(item)
                    .getPath()
                    .equals("stained_joist");
        if (isHiddenPotion(stack.get(DataComponents.POTION_CONTENTS)))
            return true;
        if (!Feature.TREASURE_HUNTER.enabled() && hasTreasureHunter(stack.get(DataComponents.STORED_ENCHANTMENTS)))
            return true;
        return anyOff(items().get(item));
    }

    // Whether a fluid should be hidden
    public static boolean fluid(Fluid fluid) {
        return anyOff(fluids().get(fluid));
    }

    private static boolean anyOff(@Nullable List<Feature> features) {
        return features != null && features.stream()
                .anyMatch(feature -> !feature.enabled());
    }

    // Whether a fluid should be hidden, or the potion it holds
    public static boolean fluid(FluidStack stack) {
        return fluid(stack.getFluid()) || isHiddenPotion(stack.get(DataComponents.POTION_CONTENTS));
    }

    private static boolean isHiddenPotion(@Nullable PotionContents contents) {
        return contents != null && contents.potion()
                .filter(potion -> potion.unwrapKey()
                        .filter(key -> key.location()
                                .getNamespace()
                                .equals(CreateRancher.MOD_ID))
                        .isPresent())
                .filter(potion -> {
                    Feature ingredient = PotionRegistry.ingredientFeature(potion);
                    return !Feature.POTIONS.enabled() || ingredient != null && !ingredient.enabled();
                })
                .isPresent();
    }

    private static boolean hasTreasureHunter(@Nullable ItemEnchantments enchantments) {
        return enchantments != null && enchantments.keySet()
                .stream()
                .anyMatch(holder -> holder.is(TREASURE_HUNTER));
    }

    private static Map<Item, List<Feature>> items() {
        if (items == null) {
            Map<Item, List<Feature>> map = new HashMap<>();
            add(map, Feature.MECHANICAL_HERDER, BlockRegistry.MECHANICAL_HERDER);
            add(map, Feature.MECHANICAL_FEEDER, BlockRegistry.MECHANICAL_FEEDER);
            add(map, Feature.MECHANICAL_SHEARER, BlockRegistry.MECHANICAL_SHEARER);
            add(map, Feature.MECHANICAL_FISHER, BlockRegistry.MECHANICAL_FISHER);
            add(map, Feature.SCREW_CONVEYOR, BlockRegistry.SCREW_CONVEYOR);
            add(map, Feature.LIVESTOCK_DRAIN, BlockRegistry.LIVESTOCK_DRAIN);
            add(map, Feature.SMART_DEPOT, BlockRegistry.SMART_DEPOT);
            add(map, Feature.LIQUID_BLAZE_BURNER, BlockRegistry.LIQUID_BLAZE_BURNER);
            add(map, Feature.CRATE, BlockRegistry.CRATE);
            add(map, Feature.FISHING_NET, ItemRegistry.FISHING_NET);
            add(map, Feature.SATCHEL, ItemRegistry.SATCHEL);
            add(map, Feature.ALFALFA, ItemRegistry.ALFALFA, ItemRegistry.ALFALFA_SEEDS, ItemRegistry.ALFALFA_POWDER,
                    BlockRegistry.ALFALFA_BALE);
            add(map, Feature.WILD_ALFALFA, BlockRegistry.WILD_ALFALFA);
            add(map, Feature.ALFALFA_PELLETS, ItemRegistry.ALFALFA_PELLETS);
            add(map, Feature.DUNG_AND_MANURE, BlockRegistry.DUNG, ItemRegistry.MANURE, BlockRegistry.MANURE_BLOCK);
            add(map, Feature.MANURE_FARMLAND, BlockRegistry.MANURE_FARMLAND);
            add(map, Feature.TANNIN, ItemRegistry.TANNIC_POWDER, bucket(FluidRegistry.TANNIN));
            add(map, Feature.BIOFUEL, bucket(FluidRegistry.BIOFUEL));
            add(map, Feature.STAINED_WOOD, BlockRegistry.STAINED_LOG, BlockRegistry.STAINED_WOOD,
                    BlockRegistry.STRIPPED_STAINED_LOG, BlockRegistry.STRIPPED_STAINED_WOOD, BlockRegistry.STAINED_PLANKS,
                    BlockRegistry.STAINED_STAIRS, BlockRegistry.STAINED_SLAB, BlockRegistry.STAINED_FENCE,
                    BlockRegistry.STAINED_FENCE_GATE, BlockRegistry.STAINED_DOOR, BlockRegistry.STAINED_TRAPDOOR,
                    BlockRegistry.STAINED_PRESSURE_PLATE, BlockRegistry.STAINED_BUTTON, ItemRegistry.STAINED_SIGN,
                    ItemRegistry.STAINED_HANGING_SIGN);
            add(map, Feature.NEW_STEWS, ItemRegistry.BEEF_STEW, ItemRegistry.CHICKEN_STEW, ItemRegistry.PORK_STEW,
                    ItemRegistry.MUTTON_STEW, ItemRegistry.CAN_OF_BEEF_STEW, ItemRegistry.CAN_OF_CHICKEN_STEW,
                    ItemRegistry.CAN_OF_PORK_STEW, ItemRegistry.CAN_OF_MUTTON_STEW, bucket(FluidRegistry.BEEF_STEW),
                    bucket(FluidRegistry.CHICKEN_STEW), bucket(FluidRegistry.PORK_STEW),
                    bucket(FluidRegistry.MUTTON_STEW));
            add(map, Feature.CANS, ItemRegistry.EMPTY_CAN, ItemRegistry.CAN_OF_MILK, ItemRegistry.CAN_OF_CHOCOLATE_MILK,
                    ItemRegistry.CAN_OF_MUSHROOM_STEW, ItemRegistry.CAN_OF_RABBIT_STEW, ItemRegistry.CAN_OF_BEETROOT_SOUP,
                    ItemRegistry.CAN_OF_SUSPICIOUS_STEW, ItemRegistry.CAN_OF_BEEF_STEW, ItemRegistry.CAN_OF_CHICKEN_STEW,
                    ItemRegistry.CAN_OF_PORK_STEW, ItemRegistry.CAN_OF_MUTTON_STEW);
            add(map, Feature.STEW_BUCKETS, bucket(FluidRegistry.MUSHROOM_STEW), bucket(FluidRegistry.RABBIT_STEW),
                    bucket(FluidRegistry.BEETROOT_SOUP), bucket(FluidRegistry.BEEF_STEW),
                    bucket(FluidRegistry.CHICKEN_STEW), bucket(FluidRegistry.PORK_STEW),
                    bucket(FluidRegistry.MUTTON_STEW));
            add(map, Feature.CHOCOLATE_MILK, ItemRegistry.CHOCOLATE_MILK_BUCKET, ItemRegistry.CAN_OF_CHOCOLATE_MILK);
            items = map;
        }
        return items;
    }

    private static Map<Fluid, List<Feature>> fluids() {
        if (fluids == null) {
            Map<Fluid, List<Feature>> map = new HashMap<>();
            addFluids(map, Feature.TANNIN, FluidRegistry.TANNIN);
            addFluids(map, Feature.BIOFUEL, FluidRegistry.BIOFUEL);
            addFluids(map, Feature.NEW_STEWS, FluidRegistry.BEEF_STEW, FluidRegistry.CHICKEN_STEW,
                    FluidRegistry.PORK_STEW, FluidRegistry.MUTTON_STEW);
            addFluids(map, Feature.STEW_BUCKETS, FluidRegistry.MUSHROOM_STEW, FluidRegistry.RABBIT_STEW,
                    FluidRegistry.BEETROOT_SOUP, FluidRegistry.SUSPICIOUS_STEW, FluidRegistry.BEEF_STEW,
                    FluidRegistry.CHICKEN_STEW, FluidRegistry.PORK_STEW, FluidRegistry.MUTTON_STEW);
            addFluids(map, Feature.CHOCOLATE_MILK, FluidRegistry.CHOCOLATE_MILK);
            fluids = map;
        }
        return fluids;
    }

    private static ItemLike bucket(FluidEntry<?> fluid) {
        return () -> fluid.get()
                .getBucket();
    }

    private static void add(Map<Item, List<Feature>> map, Feature feature, ItemLike... things) {
        for (ItemLike thing : things)
            put(map, thing.asItem(), feature);
    }

    private static <T> void put(Map<T, List<Feature>> map, T thing, Feature feature) {
        map.merge(thing, List.of(feature), (a, b) -> Stream.concat(a.stream(), b.stream())
                .toList());
    }

    @SafeVarargs
    private static void addFluids(Map<Fluid, List<Feature>> map, Feature feature,
                                  FluidEntry<? extends Fluid>... entries) {
        for (FluidEntry<? extends Fluid> entry : entries) {
            put(map, entry.get(), feature);
            put(map, entry.get()
                    .getSource(), feature);
        }
    }
}
