package com.halex.createrancher.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.neoforge.common.conditions.ICondition;

// Loads a recipe or data file only while its feature is on
public record FeatureCondition(Feature feature) implements ICondition {

    public static final MapCodec<FeatureCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Feature.CODEC.fieldOf("feature")
                            .forGetter(FeatureCondition::feature))
            .apply(instance, FeatureCondition::new));

    @Override
    public boolean test(IContext context) {
        return feature.enabled();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
