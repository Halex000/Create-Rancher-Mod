package com.halex.createrancher;

import net.neoforged.neoforge.common.ModConfigSpec;

// Settings read before blocks and items are registered
public class StartupConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DISABLE_MODDED_JOISTS = BUILDER
            .comment("Stops Wooden Joists being made for other mods' woods. Changes apply after restarting.")
            .define("disableModdedJoists", false);

    public static final ModConfigSpec SPEC = BUILDER.build();
}
