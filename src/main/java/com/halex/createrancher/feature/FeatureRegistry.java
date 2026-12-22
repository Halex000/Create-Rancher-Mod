package com.halex.createrancher.feature;

import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.halex.createrancher.CreateRancher;
import com.halex.createrancher.content.joist.GeneratedPack;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// Registers the feature conditions and the data only loaded while a feature is on
public class FeatureRegistry {

    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, CreateRancher.MOD_ID);
    private static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, CreateRancher.MOD_ID);

    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> LOOT_CONDITION =
            LOOT_CONDITIONS.register("feature", () -> new LootItemConditionType(FeatureLootCondition.CODEC));

    public static void register(IEventBus modBus) {
        CONDITIONS.register("feature", () -> FeatureCondition.CODEC);
        CONDITIONS.register(modBus);
        LOOT_CONDITIONS.register(modBus);
        modBus.addListener(Feature::readConfig);
        modBus.addListener(FeatureRegistry::addPacks);
    }

    // Puts Treasure Hunter on enchanting tables and in loot while it's on
    private static void addPacks(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA || !Feature.TREASURE_HUNTER.enabled())
            return;
        event.addRepositorySource(packs -> packs.accept(GeneratedPack.create(CreateRancher.MOD_ID + "_treasure_hunter",
                "Create Rancher Treasure Hunter", PackType.SERVER_DATA, () -> Map.of(
                        "data/minecraft/tags/enchantment/in_enchanting_table.json", treasureHunterTag(),
                        "data/minecraft/tags/enchantment/on_random_loot.json", treasureHunterTag()))));
    }

    private static JsonElement treasureHunterTag() {
        JsonArray values = new JsonArray();
        values.add(CreateRancher.MOD_ID + ":treasure_hunter");
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", values);
        return tag;
    }

    // A feature condition for data made in code
    public static JsonObject condition(Feature feature) {
        JsonObject condition = new JsonObject();
        condition.addProperty("type", CreateRancher.MOD_ID + ":feature");
        condition.addProperty("feature", feature.id());
        return condition;
    }
}
