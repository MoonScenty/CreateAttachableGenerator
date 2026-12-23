package me.moonscenty.createattachablegenerator;

import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlock;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateAttachableGenerator.MODID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateAttachableGenerator.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateAttachableGenerator.MODID);

    public static final DeferredBlock<AttachableGeneratorBlock> ATTACHABLE_GENERATOR = BLOCKS.registerBlock(
            "attachable_generator", AttachableGeneratorBlock::new, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .requiresCorrectToolForDrops()
                    .noOcclusion());

    public static final DeferredItem<BlockItem> ATTACHABLE_GENERATOR_ITEM = ITEMS.registerSimpleBlockItem(ATTACHABLE_GENERATOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AttachableGeneratorBlockEntity>> ATTACHABLE_GENERATOR_ENTITY =
            BLOCK_ENTITIES.register("attachable_generator", () -> BlockEntityType.Builder
                    .of(AttachableGeneratorBlockEntity::new, ATTACHABLE_GENERATOR.get())
                    .build(null));

    private ModRegistry() {
    }

    static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
    }
}
