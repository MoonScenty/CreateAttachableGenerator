package me.moonscenty.createattachablegenerator.client;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlock;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlockEntity;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/** Fallback shaft renderer for when Flywheel's instanced rendering is off. */
public class AttachableGeneratorRenderer extends KineticBlockEntityRenderer<AttachableGeneratorBlockEntity> {
    public AttachableGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected SuperByteBuffer getRotatedModel(AttachableGeneratorBlockEntity be, BlockState state) {
        return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                state.getValue(AttachableGeneratorBlock.FACING).getOpposite());
    }
}
