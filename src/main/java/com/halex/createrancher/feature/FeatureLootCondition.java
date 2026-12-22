package com.halex.createrancher.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

// Lets a loot entry drop only while its feature is on
public record FeatureLootCondition(Feature feature) implements LootItemCondition {

    public static final MapCodec<FeatureLootCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Feature.CODEC.fieldOf("feature")
                            .forGetter(FeatureLootCondition::feature))
            .apply(instance, FeatureLootCondition::new));

    @Override
    public LootItemConditionType getType() {
        return FeatureRegistry.LOOT_CONDITION.get();
    }

    @Override
    public boolean test(LootContext context) {
        return feature.enabled();
    }
}
