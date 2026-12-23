package me.moonscenty.createattachablegenerator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Server config, so clients always use the values of the world they are playing in. */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ALLOWED_BLOCKS = BUILDER
            .comment("Blocks the generator may supply with FE.",
                    "Use a block id (\"modid:block\") or a block tag (\"#modid:tag\").")
            .translation("createattachablegenerator.configuration.allowedBlocks")
            .defineListAllowEmpty("allowedBlocks", List.of(), () -> "", Config::isValidEntry);

    public static final ModConfigSpec.IntValue CAPACITY = BUILDER
            .comment("How much FE the generator can store.")
            .translation("createattachablegenerator.configuration.capacity")
            .defineInRange("capacity", 100_000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue FE_PER_TICK_PER_RPM = BUILDER
            .comment("FE generated each tick for every RPM of rotation speed.")
            .translation("createattachablegenerator.configuration.fePerTickPerRpm")
            .defineInRange("fePerTickPerRpm", 1.0, 0.0, 1_000_000.0);

    public static final ModConfigSpec.DoubleValue STRESS_IMPACT = BUILDER
            .comment("Stress impact in SU for every RPM of rotation speed.")
            .translation("createattachablegenerator.configuration.stressImpact")
            .defineInRange("stressImpact", 8.0, 0.0, 1_000_000.0);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static volatile AllowList allowList = new AllowList(List.of(), Set.of(), List.of());

    private Config() {
    }

    public static boolean isAllowed(BlockState state) {
        List<? extends String> entries = ALLOWED_BLOCKS.get();
        AllowList current = allowList;
        // The config hands out the same list instance until it is changed or reloaded.
        if (current.source != entries)
            allowList = current = AllowList.parse(entries);
        return current.contains(state);
    }

    static double stressImpact() {
        return SPEC.isLoaded() ? STRESS_IMPACT.get() : STRESS_IMPACT.getDefault();
    }

    private static boolean isValidEntry(Object entry) {
        return entry instanceof String text && !text.isBlank()
                && ResourceLocation.tryParse(text.startsWith("#") ? text.substring(1) : text) != null;
    }

    private record AllowList(List<? extends String> source, Set<Block> blocks, List<TagKey<Block>> tags) {
        static AllowList parse(List<? extends String> entries) {
            Set<Block> blocks = new HashSet<>();
            List<TagKey<Block>> tags = new ArrayList<>();
            for (String entry : entries) {
                if (entry.startsWith("#")) {
                    tags.add(TagKey.create(Registries.BLOCK, ResourceLocation.parse(entry.substring(1))));
                    continue;
                }
                ResourceLocation id = ResourceLocation.parse(entry);
                BuiltInRegistries.BLOCK.getOptional(id).ifPresentOrElse(blocks::add,
                        () -> CreateAttachableGenerator.LOGGER.warn("Unknown block in allowedBlocks: {}", id));
            }
            return new AllowList(entries, blocks, tags);
        }

        boolean contains(BlockState state) {
            return blocks.contains(state.getBlock()) || tags.stream().anyMatch(state::is);
        }
    }
}
