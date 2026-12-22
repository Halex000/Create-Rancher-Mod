package com.halex.createrancher.content.screwconveyor;

import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.world.level.Level;

// Counts ticks for screw conveyors in Ponder scenes
public final class ScrewConveyorPonderTicks {

    // Added to Ponder's scenes by PonderSceneMixin
    public interface Counted {
        long createrancher$ticks();
    }

    private ScrewConveyorPonderTicks() {}

    static long now(Level level) {
        if (level instanceof PonderLevel ponder && ponder.scene instanceof Counted scene)
            return scene.createrancher$ticks();
        return ScrewConveyorBlockEntity.clientTick;
    }
}
