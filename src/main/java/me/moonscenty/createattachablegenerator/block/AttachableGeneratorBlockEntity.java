package me.moonscenty.createattachablegenerator.block;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import me.moonscenty.createattachablegenerator.Config;
import me.moonscenty.createattachablegenerator.CreateAttachableGenerator;
import me.moonscenty.createattachablegenerator.ModRegistry;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Turns rotation into FE and pushes it out of the front.
 * No energy capability is registered for this block, so nothing can pull FE out of it.
 */
public class AttachableGeneratorBlockEntity extends KineticBlockEntity {
    private int energy;
    /** Generated FE below one whole unit, carried over so slow speeds are not rounded away. */
    private double partialEnergy;
    private int syncedEnergy;

    public AttachableGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.ATTACHABLE_GENERATOR_ENTITY.get(), pos, state);
    }

    public int getEnergy() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int before = energy;
        generate();
        supplyFront();
        if (energy != before)
            level.blockEntityChanged(worldPosition);
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide && energy != syncedEnergy) {
            syncedEnergy = energy;
            sendData();
        }
    }

    private double generationPerTick() {
        return Math.abs(getSpeed()) * Config.FE_PER_TICK_PER_RPM.get();
    }

    private void generate() {
        double total = energy + partialEnergy + generationPerTick();
        int capacity = Config.CAPACITY.get();
        if (total >= capacity) {
            energy = capacity;
            partialEnergy = 0;
        } else {
            energy = (int) total;
            partialEnergy = total - energy;
        }
    }

    private void supplyFront() {
        if (energy == 0)
            return;
        Direction front = getBlockState().getValue(AttachableGeneratorBlock.FACING);
        BlockPos targetPos = worldPosition.relative(front);
        if (!level.isLoaded(targetPos))
            return;
        BlockState target = level.getBlockState(targetPos);
        if (!Config.isAllowed(target))
            return;
        IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, targetPos, target, null, front.getOpposite());
        if (storage != null)
            energy -= storage.receiveEnergy(energy, false);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy);
        if (!clientPacket)
            tag.putDouble("PartialEnergy", partialEnergy);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy = Math.max(0, tag.getInt("Energy"));
        if (!clientPacket)
            partialEnergy = tag.getDouble("PartialEnergy");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        lang().translate("gui.goggles.title").forGoggles(tooltip);
        addStat(tooltip, "gui.goggles.stored", String.format("%,d / %,d FE", energy, Config.CAPACITY.get()));
        addStat(tooltip, "gui.goggles.generation", String.format("%,.1f FE/t", generationPerTick()));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static void addStat(List<Component> tooltip, String key, String value) {
        lang().translate(key).style(ChatFormatting.GRAY).forGoggles(tooltip);
        lang().text(value).style(ChatFormatting.AQUA).forGoggles(tooltip, 1);
    }

    private static LangBuilder lang() {
        return new LangBuilder(CreateAttachableGenerator.MODID);
    }
}
