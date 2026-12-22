package com.halex.createrancher.content.screwconveyor;

import com.halex.createrancher.CreateRancher;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// Counts client ticks for screw conveyors
@EventBusSubscriber(modid = CreateRancher.MOD_ID, value = Dist.CLIENT)
public class ScrewConveyorClientTicks {

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre event) {
        ScrewConveyorBlockEntity.clientTick++;
    }
}
