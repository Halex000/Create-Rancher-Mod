package com.halex.createrancher.feature;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import com.halex.createrancher.CommonConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

// The parts of the mod that the common config can turn off
public enum Feature {
    FISHING_NET(Group.MISCELLANEOUS, "disableFishingNet",
            "Removes the Fishing Net's recipe, the net from the fishing loot pool, the villager net trade, and hides "
                    + "it from the creative inventory and JEI. The Mechanical Fisher and Treasure Hunter enchantment "
                    + "are also disabled."),
    TREASURE_HUNTER(Group.MISCELLANEOUS, "disableTreasureHunter",
            "Removes Treasure Hunter from the enchanting tables pool and out of loot, and hides its enchanted book "
                    + "from the creative inventory and JEI.",
            FISHING_NET),
    JOISTS(Group.MISCELLANEOUS, "disableJoists",
            "Removes every Wooden Joist recipe and hides the joists from the creative inventory and JEI."),
    POTIONS(Group.MISCELLANEOUS, "disableNewPotions",
            "Removes the potions this mod lets you brew, and hides them from the creative inventory and JEI."),
    SATCHEL(Group.MISCELLANEOUS, "disableSatchel",
            "Removes the Satchel's recipe and hides it from the creative inventory and JEI."),
    SPOUT_TWEAKS(Group.MISCELLANEOUS, "disableSpoutTweaks",
            "Stops buckets having a right-click interaction with Create's spout."),
    DIRT_RECIPES(Group.MISCELLANEOUS, "disableNewDirtRecipes",
            "Removes the dirt, coarse dirt, and mycelium recipes added by the mod."),
    SUGAR_RECIPE(Group.MISCELLANEOUS, "disableSugarFromSweetBerries",
            "Removes the recipe that turns Sweet Berries into Sugar."),
    SPECIALTY_LAVA(Group.MISCELLANEOUS, "disableSpecialtyLavaGenerators",
            "Disables custom lava generators for blackstone, deepslate, and dripstone using the mod's fluids. "
                    + "Replaces them with cobblestone."),
    GRATE_BELTS(Group.MECHANICAL_BLOCKS, "disableItemGrateBelts",
            "Stops Item Grates going on belts. With grilling also disabled the Item Grate is hidden from the creative "
                    + "inventory and JEI and has no recipe."),
    GRATE_GRILLS(Group.MECHANICAL_BLOCKS, "disableItemGrateGrilling",
            "Stops Item Grates turning campfires and cauldrons into grills. With belts also disabled the Item Grate "
                    + "is hidden from the creative inventory and JEI and has no recipe."),
    LIQUID_BLAZE_BURNER(Group.MECHANICAL_BLOCKS, "disableLiquidBlazeBurner",
            "Removes the Liquid Blaze Burner's recipe and hides it from the creative inventory and JEI."),
    LIVESTOCK_DRAIN(Group.MECHANICAL_BLOCKS, "disableLivestockDrain",
            "Removes the Livestock Drain's recipe and hides it from the creative inventory and JEI."),
    MECHANICAL_FEEDER(Group.MECHANICAL_BLOCKS, "disableMechanicalFeeder",
            "Removes the Mechanical Feeder's recipe and hides it from the creative inventory and JEI."),
    MECHANICAL_FISHER(Group.MECHANICAL_BLOCKS, "disableMechanicalFisher",
            "Removes the Mechanical Fisher's recipe and hides it from the creative inventory and JEI.",
            FISHING_NET),
    MECHANICAL_HERDER(Group.MECHANICAL_BLOCKS, "disableMechanicalHerder",
            "Removes the Mechanical Herder's recipe and hides it from the creative inventory and JEI."),
    MECHANICAL_SHEARER(Group.MECHANICAL_BLOCKS, "disableMechanicalShearer",
            "Removes the Mechanical Shearer's recipe and hides it from the creative inventory and JEI."),
    SCREW_CONVEYOR(Group.MECHANICAL_BLOCKS, "disableScrewConveyor",
            "Removes the Screw Conveyor's recipe and hides it from the creative inventory and JEI."),
    SMART_DEPOT(Group.MECHANICAL_BLOCKS, "disableSmartDepot",
            "Removes the Smart Depot's recipe and hides it from the creative inventory and JEI."),
    ALFALFA(Group.ALFALFA, "disableAllAlfalfaFeatures",
            "Removes Alfalfa from world generation, village farms, villager and wandering trader trades, also removes "
                    + "every alfalfa recipe, and hides the alfalfa items from the creative inventory and JEI."),
    WILD_ALFALFA(Group.ALFALFA, "disableWildAlfalfaGeneration",
            "Stops Wild Alfalfa generating in the world and hides it from the creative inventory and JEI. Village "
                    + "farms and trades can still have Alfalfa.", ALFALFA),
    ALFALFA_VILLAGES(Group.ALFALFA, "disableAlfalfaVillageGeneration",
            "Stops Alfalfa generating in village farms.", ALFALFA),
    ALFALFA_TRADES(Group.ALFALFA, "disableAlfalfaTrades",
            "Removes Alfalfa from villager and wandering trader trades.", ALFALFA),
    ALFALFA_RECIPES(Group.ALFALFA, "disableExtraAlfalfaRecipes",
            "Removes every recipe that uses Alfalfa except for Alfalfa Powder, Alfalfa Pellets, Alfalfa Bales, and "
                    + "Manure.",
            ALFALFA),
    ALFALFA_PELLETS(Group.ALFALFA, "disableAlfalfaPellets",
            "Removes the Alfalfa Pellets recipe and hides them from the creative inventory and JEI.", ALFALFA),
    DUNG_AND_MANURE(Group.DUNG_AND_MANURE, "disableAllDungFeatures",
            "Stops animals dropping Dung, removes every recipe that makes or uses Dung and Manure, and hides them from "
                    + "the creative inventory and JEI. Biofuel, Manure Farmland, and the nausea and blindness potions "
                    + "are also disabled."),
    DUNG_RECIPES(Group.DUNG_AND_MANURE, "disableExtraDungRecipes",
            "Removes every recipe that uses Dung or Manure except for Manure, Blocks of Manure, and Biofuel.",
            DUNG_AND_MANURE),
    BIOFUEL(Group.DUNG_AND_MANURE, "disableBiofuel",
            "Removes Biofuel's recipe and its use as a fuel, and hides it from the creative inventory and JEI.",
            DUNG_AND_MANURE),
    MANURE_FARMLAND(Group.DUNG_AND_MANURE, "disableManureFarmland",
            "Stops hoes turning Manure Blocks into Manure Farmland and hides Manure Farmland from the creative "
                    + "inventory and JEI.", DUNG_AND_MANURE),
    MANURE_BONEMEAL(Group.DUNG_AND_MANURE, "disableManureBonemeal",
            "Stops Manure working like Bone Meal.", DUNG_AND_MANURE),
    TANNIN(Group.TANNIN_AND_STAINED_WOOD, "disableAllTanninFeatures",
            "Removes Tannin, Tannic Powder and every recipe that uses them, and hides them from the creative inventory "
                    + "and JEI. The haste and mining fatigue potions, stained wood, and Crates are also disabled."),
    TANNIN_RECIPES(Group.TANNIN_AND_STAINED_WOOD, "disableExtraTanninRecipes",
            "Removes the leather, builder's tea, and black dye recipes that use Tannin."),
    STAINED_WOOD(Group.TANNIN_AND_STAINED_WOOD, "disableStainedWood",
            "Removes every stained wood recipe and hides the stained wood set from the creative inventory and JEI. "
                    + "Crates stay but lose their recipe.",
            TANNIN),
    CRATE(Group.TANNIN_AND_STAINED_WOOD, "disableCrates",
            "Removes the Crate's recipe and hides it from the creative inventory and JEI.", TANNIN),
    CANS(Group.FOOD, "disableCans",
            "Removes cans and every canning recipe and hides them from the creative inventory and JEI."),
    NEW_STEWS(Group.FOOD, "disableNewStews",
            "Removes the beef, chicken, pork and mutton stews and their fluids, recipes and cans, and hides them from "
                    + "the creative inventory and JEI."),
    STEW_BUCKETS(Group.FOOD, "disableStewBuckets",
            "Removes the stew fluids and their buckets and hides them from the creative inventory and JEI. Bowls and "
                    + "cans of stew can still be crafted and Livestock Drains collect milk from mooshrooms instead of "
                    + "stew."),
    RABBIT_STEW_RECIPE(Group.FOOD, "disableRabbitStewRecipeTweak",
            "Brings back the vanilla Rabbit Stew recipe for bowls and cans."),
    CHOCOLATE_MILK(Group.FOOD, "disableChocolateMilk",
            "Removes Chocolate Milk and its recipes and hides it from the creative inventory and JEI.");

    private static final Map<String, Feature> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(Feature::id, Function.identity()));
    public static final Codec<Feature> CODEC = Codec.STRING.comapFlatMap(id -> {
        Feature feature = BY_ID.get(id);
        return feature == null ? DataResult.error(() -> "Unknown feature " + id) : DataResult.success(feature);
    }, Feature::id);

    private final Group group;
    private final String configKey;
    private final String comment;
    @Nullable
    private final Feature needs;
    private ModConfigSpec.BooleanValue disabled;
    private boolean off;

    Feature(Group group, String configKey, String comment) {
        this(group, configKey, comment, null);
    }

    // A feature that also goes when the one it needs is off
    Feature(Group group, String configKey, String comment, @Nullable Feature needs) {
        this.group = group;
        this.configKey = configKey;
        this.comment = comment;
        this.needs = needs;
    }

    // Adds a setting for every feature in its group's section
    public static void defineAll(ModConfigSpec.Builder builder) {
        for (Group group : Group.values()) {
            builder.push(group.configKey);
            for (Feature feature : values())
                if (feature.group == group)
                    feature.disabled = builder.comment(feature.comment)
                            .define(feature.configKey, false);
            builder.pop();
        }
    }

    // Reads every setting once, so later changes wait for a restart
    public static void readConfig(ModConfigEvent.Loading event) {
        if (event.getConfig()
                .getSpec() != CommonConfig.SPEC)
            return;
        for (Feature feature : values())
            feature.off = feature.disabled.get();
    }

    // Whether this part of the mod is on. Everything counts as on until the config has loaded.
    public boolean enabled() {
        return !off && (needs == null || needs.enabled());
    }

    // Whether any part of the mod is off
    public static boolean anyOff() {
        for (Feature feature : values())
            if (feature.off)
                return true;
        return false;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    // The config sections, each with its own menu in Create's config screen
    private enum Group {
        MECHANICAL_BLOCKS("mechanicalBlocks"),
        ALFALFA("alfalfa"),
        DUNG_AND_MANURE("dung&Manure"),
        TANNIN_AND_STAINED_WOOD("tannin&StainedWood"),
        FOOD("food"),
        MISCELLANEOUS("miscellaneous");

        private final String configKey;

        Group(String configKey) {
            this.configKey = configKey;
        }
    }
}
