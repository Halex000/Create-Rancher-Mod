package com.halex.createrancher.ponder;

import com.halex.createrancher.feature.Hidden;
import com.halex.createrancher.feature.Feature;
import com.halex.createrancher.CreateRancher;
import com.halex.createrancher.index.BlockRegistry;
import com.halex.createrancher.index.ItemRegistry;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;

import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.SharedTextRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class CreateRancherPonderPlugin implements PonderPlugin {

    public static final ResourceLocation RANCHING = CreateRancher.asResource("ranching");

    @Override
    public String getModId() {
        return CreateRancher.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> entries = helper.withKeyFunction(RegistryEntry::getId);
        if (Feature.MECHANICAL_HERDER.enabled())
            entries.forComponents(BlockRegistry.MECHANICAL_HERDER)
                    .addStoryBoard("mechanical_herder/pen", HerderScenes::movingAnimals, RANCHING)
                    .addStoryBoard("mechanical_herder/pen", HerderScenes::filtering, RANCHING);
        if (Feature.MECHANICAL_FEEDER.enabled())
            entries.forComponents(BlockRegistry.MECHANICAL_FEEDER)
                    .addStoryBoard("mechanical_feeder/pen", FeederScenes::breeding, RANCHING);
        if (Feature.MECHANICAL_SHEARER.enabled())
            entries.forComponents(BlockRegistry.MECHANICAL_SHEARER)
                    .addStoryBoard("mechanical_shearer/pen", ShearerScenes::shearing, RANCHING);
        if (Feature.MECHANICAL_FISHER.enabled())
            entries.forComponents(BlockRegistry.MECHANICAL_FISHER)
                    .addStoryBoard("mechanical_fisher/pond", FisherScenes::fishing, RANCHING);
        if (Feature.GRATE_BELTS.enabled())
            entries.forComponents(ItemRegistry.ITEM_GRATE)
                    .addStoryBoard("item_grate/belt", GrateScenes::belts, AllCreatePonderTags.LOGISTICS);
        if (Feature.GRATE_GRILLS.enabled())
            entries.forComponents(ItemRegistry.ITEM_GRATE)
                    .addStoryBoard("item_grate/grills", GrateScenes::grills);
        if (Feature.SCREW_CONVEYOR.enabled())
            entries.forComponents(BlockRegistry.SCREW_CONVEYOR)
                    .addStoryBoard("screw_conveyor/screw_conveyor", ScrewConveyorScenes::screwConveyor,
                            AllCreatePonderTags.LOGISTICS);
        if (Feature.SMART_DEPOT.enabled())
            entries.forComponents(BlockRegistry.SMART_DEPOT)
                    .addStoryBoard("smart_depot/depot", SmartDepotScenes::usingTheSmartDepot,
                            AllCreatePonderTags.LOGISTICS)
                    .addStoryBoard("smart_depot/processing", SmartDepotScenes::processing);
        if (Feature.LIVESTOCK_DRAIN.enabled())
            entries.forComponents(BlockRegistry.LIVESTOCK_DRAIN)
                    .addStoryBoard("livestock_drain/milking", LivestockDrainScenes::milking, RANCHING)
                    .addStoryBoard("livestock_drain/storing", LivestockDrainScenes::storing,
                            AllCreatePonderTags.FLUIDS);
        if (Feature.LIQUID_BLAZE_BURNER.enabled())
            entries.forComponents(BlockRegistry.LIQUID_BLAZE_BURNER)
                    .addStoryBoard("liquid_blaze_burner/burning", LiquidBlazeBurnerScenes::burning,
                            AllCreatePonderTags.FLUIDS);
    }

    // Text for Create's spout scene
    @Override
    public void registerSharedText(SharedTextRegistrationHelper helper) {
        helper.registerSharedText("spout_buckets", "Right-clicking a Spout with a bucket pours it in, or with an empty "
                + "bucket fills it from the Spout");
        helper.registerSharedText("spout_pipes", "Pipes can also be used to supply it with fluids");
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        helper.registerTag(RANCHING)
                .addToIndex()
                .item(BlockRegistry.MECHANICAL_HERDER.get(), true, false)
                .title("Ranching")
                .description("Machines that look after your animals")
                .register();

        PonderTagRegistrationHelper<ItemProviderEntry<?, ?>> entries = helper.withKeyFunction(RegistryEntry::getId);
        tag(entries, RANCHING, BlockRegistry.MECHANICAL_HERDER, BlockRegistry.MECHANICAL_FEEDER,
                BlockRegistry.MECHANICAL_FISHER, BlockRegistry.MECHANICAL_SHEARER, BlockRegistry.LIVESTOCK_DRAIN);
        tag(entries, AllCreatePonderTags.FLUIDS, BlockRegistry.LIVESTOCK_DRAIN, BlockRegistry.LIQUID_BLAZE_BURNER);
        tag(entries, AllCreatePonderTags.LOGISTICS, ItemRegistry.ITEM_GRATE, BlockRegistry.SCREW_CONVEYOR,
                BlockRegistry.SMART_DEPOT);
        tag(entries, AllCreatePonderTags.KINETIC_APPLIANCES, BlockRegistry.MECHANICAL_HERDER,
                BlockRegistry.MECHANICAL_FEEDER, BlockRegistry.MECHANICAL_SHEARER, BlockRegistry.MECHANICAL_FISHER);
    }

    // Adds the items that aren't hidden to a Ponder tag
    private static void tag(PonderTagRegistrationHelper<ItemProviderEntry<?, ?>> entries, ResourceLocation tag,
                            ItemProviderEntry<?, ?>... items) {
        var builder = entries.addToTag(tag);
        for (ItemProviderEntry<?, ?> item : items)
            if (!Hidden.item(item.asStack()))
                builder.add(item);
    }
}
