package me.moonscenty.createattachablegenerator.gametest;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import me.moonscenty.createattachablegenerator.Config;
import me.moonscenty.createattachablegenerator.CreateAttachableGenerator;
import me.moonscenty.createattachablegenerator.ModRegistry;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlock;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.GameTestHooks;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(CreateAttachableGenerator.MODID)
@PrefixGameTestTemplate(false)
public class AttachableGeneratorTests {
    private static final BlockPos TARGET = new BlockPos(2, 1, 1);
    private static final BlockPos GENERATOR = new BlockPos(2, 1, 2);
    private static final BlockPos MOTOR = new BlockPos(2, 1, 3);
    /** Gold, diamond and white wool all accept FE. Only gold (by id) and wool (by tag) are allowed. */
    private static final List<String> ALLOWED = List.of("minecraft:gold_block", "#minecraft:wool");
    private static final Map<BlockPos, EnergyStorage> RECEIVERS = new ConcurrentHashMap<>();

    @EventBusSubscriber(modid = CreateAttachableGenerator.MODID)
    static class Receivers {
        @SubscribeEvent
        static void register(RegisterCapabilitiesEvent event) {
            if (GameTestHooks.isGametestServer())
                event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, be, side) ->
                        RECEIVERS.computeIfAbsent(pos.immutable(), p -> new EnergyStorage(Integer.MAX_VALUE)),
                        Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK, Blocks.WHITE_WOOL);
        }
    }

    private static AttachableGeneratorBlockEntity generator(GameTestHelper helper, int energy) {
        Config.ALLOWED_BLOCKS.set(ALLOWED);
        helper.setBlock(GENERATOR, ModRegistry.ATTACHABLE_GENERATOR.get().defaultBlockState()
                .setValue(AttachableGeneratorBlock.FACING, Direction.NORTH));
        AttachableGeneratorBlockEntity be = helper.getBlockEntity(GENERATOR);
        CompoundTag tag = be.saveWithoutMetadata(helper.getLevel().registryAccess());
        tag.putInt("Energy", energy);
        be.loadWithComponents(tag, helper.getLevel().registryAccess());
        return be;
    }

    private static void motor(GameTestHelper helper, BlockPos pos, Direction facing, int rpm) {
        helper.setBlock(pos, AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(DirectionalKineticBlock.FACING, facing));
        helper.runAfterDelay(2, () -> ((SmartBlockEntity) helper.getBlockEntity(pos))
                .getBehaviour(ScrollValueBehaviour.TYPE).setValue(rpm));
    }

    private static int received(GameTestHelper helper) {
        EnergyStorage storage = RECEIVERS.get(helper.absolutePos(TARGET));
        return storage == null ? 0 : storage.getEnergyStored();
    }

    private static void assertGeneration(GameTestHelper helper, int rpm) {
        AttachableGeneratorBlockEntity be = generator(helper, 0);
        motor(helper, MOTOR, Direction.NORTH, rpm);
        int[] start = new int[1];
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(Math.abs(be.getSpeed()) == rpm, "speed was " + be.getSpeed());
            start[0] = be.getEnergy();
        });
        helper.runAfterDelay(40, () -> {
            helper.assertValueEqual(be.getEnergy() - start[0], rpm * 20, "FE over 20 ticks");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void generatesAtLowSpeed(GameTestHelper helper) {
        assertGeneration(helper, 16);
    }

    @GameTest(template = "empty")
    public static void generatesMoreAtHighSpeed(GameTestHelper helper) {
        assertGeneration(helper, 256);
    }

    @GameTest(template = "empty")
    public static void onlyAcceptsRotationFromBack(GameTestHelper helper) {
        AttachableGeneratorBlockEntity be = generator(helper, 0);
        motor(helper, TARGET, Direction.SOUTH, 64);
        motor(helper, GENERATOR.east(), Direction.WEST, 64);
        helper.runAfterDelay(20, () -> {
            helper.assertValueEqual(be.getEnergy(), 0, "stored FE");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void stopsAtCapacity(GameTestHelper helper) {
        AttachableGeneratorBlockEntity be = generator(helper, Config.CAPACITY.get() - 10);
        motor(helper, MOTOR, Direction.NORTH, 256);
        helper.runAfterDelay(20, () -> {
            helper.assertValueEqual(be.getEnergy(), Config.CAPACITY.get(), "stored FE");
            helper.succeed();
        });
    }

    private static void assertSupply(GameTestHelper helper, Block target, int expected) {
        AttachableGeneratorBlockEntity be = generator(helper, 90_000);
        helper.setBlock(TARGET, target);
        RECEIVERS.remove(helper.absolutePos(TARGET));
        helper.runAfterDelay(3, () -> {
            helper.assertValueEqual(received(helper), expected, "received FE");
            helper.assertValueEqual(be.getEnergy(), 90_000 - expected, "stored FE");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void suppliesAllowedBlockAtOnce(GameTestHelper helper) {
        assertSupply(helper, Blocks.GOLD_BLOCK, 90_000);
    }

    @GameTest(template = "empty")
    public static void suppliesAllowedTag(GameTestHelper helper) {
        assertSupply(helper, Blocks.WHITE_WOOL, 90_000);
    }

    @GameTest(template = "empty")
    public static void ignoresUnlistedBlock(GameTestHelper helper) {
        assertSupply(helper, Blocks.DIAMOND_BLOCK, 0);
    }

    @GameTest(template = "empty")
    public static void exposesNoEnergyCapability(GameTestHelper helper) {
        generator(helper, 1000);
        BlockPos pos = helper.absolutePos(GENERATOR);
        for (Direction side : Direction.values())
            helper.assertTrue(helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, pos, side) == null, "exposed on " + side);
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, pos, null) == null, "exposed without side");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dropsItself(GameTestHelper helper) {
        generator(helper, 0);
        helper.getLevel().destroyBlock(helper.absolutePos(GENERATOR), true);
        helper.succeedWhen(() -> helper.assertItemEntityPresent(ModRegistry.ATTACHABLE_GENERATOR_ITEM.get(), GENERATOR, 2));
    }

    @GameTest(template = "empty")
    public static void recipeLoads(GameTestHelper helper) {
        helper.assertTrue(helper.getLevel().getRecipeManager()
                .byKey(ModRegistry.ATTACHABLE_GENERATOR.getId()).isPresent(), "recipe missing");
        helper.succeed();
    }

    private static void assertPlacement(GameTestHelper helper, Direction expected) {
        // Clicks the south face of TARGET, so the generator ends up at GENERATOR.
        BlockHitResult hit = new BlockHitResult(helper.absoluteVec(Vec3.atCenterOf(TARGET)), Direction.SOUTH,
                helper.absolutePos(TARGET), false);
        BlockPlaceContext context = new BlockPlaceContext(helper.getLevel(), helper.makeMockPlayer(GameType.SURVIVAL),
                InteractionHand.MAIN_HAND, ModRegistry.ATTACHABLE_GENERATOR_ITEM.toStack(), hit);
        BlockState state = ModRegistry.ATTACHABLE_GENERATOR.get().getStateForPlacement(context);
        helper.assertValueEqual(state.getValue(AttachableGeneratorBlock.FACING), expected, "facing");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void placementAttachesFrontToBlock(GameTestHelper helper) {
        helper.setBlock(TARGET, Blocks.GOLD_BLOCK);
        assertPlacement(helper, Direction.NORTH);
    }

    @GameTest(template = "empty")
    public static void placementAttachesBackToShaft(GameTestHelper helper) {
        helper.setBlock(TARGET, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));
        assertPlacement(helper, Direction.SOUTH);
    }
}
