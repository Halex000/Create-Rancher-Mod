package com.halex.createrancher.mixin;

import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.halex.createrancher.CreateRancher;
import com.halex.createrancher.feature.Feature;
import com.simibubi.create.foundation.data.RuntimeDataGenerator;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

// Stops Create making saw recipes for stained wood while it's disabled
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = RuntimeDataGenerator.class, remap = false)
public abstract class RuntimeDataGeneratorMixin {

    @Inject(method = "cuttingRecipes", at = @At("HEAD"), cancellable = true, require = 0)
    private static void createrancher$skipStainedWood(ResourceLocation itemId, CallbackInfo ci) {
        if (itemId.getNamespace()
                .equals(CreateRancher.MOD_ID) && !Feature.STAINED_WOOD.enabled())
            ci.cancel();
    }
}
