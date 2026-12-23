package me.moonscenty.createattachablegenerator.block;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.foundation.block.IBE;
import me.moonscenty.createattachablegenerator.ModRegistry;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** {@code FACING} is the front that supplies FE. The shaft connects to the opposite side. */
public class AttachableGeneratorBlock extends DirectionalKineticBlock implements IBE<AttachableGeneratorBlockEntity> {
    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Shapes.or(
            Block.box(1, 1, 0, 15, 15, 3),
            Block.box(3, 3, 3, 13, 13, 10),
            Block.box(2, 2, 10, 14, 14, 13),
            // Wider than the 4x4 shaft so the outline never cuts through it while it spins.
            Block.box(5, 5, 13, 11, 11, 16)), Direction.NORTH);

    public AttachableGeneratorBlock(Properties properties) {
        super(properties);
    }

    /** Attaches the front to the clicked block, or the back if the clicked block offers a shaft. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction away = context.getClickedFace();
        Direction towards = away.getOpposite();
        BlockPos clickedPos = context.getClickedPos().relative(towards);
        BlockState clicked = context.getLevel().getBlockState(clickedPos);
        boolean onShaft = clicked.getBlock() instanceof IRotate rotate
                && rotate.hasShaftTowards(context.getLevel(), clickedPos, clicked, away);
        return defaultBlockState().setValue(FACING, onShaft ? away : towards);
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<AttachableGeneratorBlockEntity> getBlockEntityClass() {
        return AttachableGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AttachableGeneratorBlockEntity> getBlockEntityType() {
        return ModRegistry.ATTACHABLE_GENERATOR_ENTITY.get();
    }
}
