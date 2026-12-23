package me.moonscenty.createattachablegenerator.client;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import me.moonscenty.createattachablegenerator.CreateAttachableGenerator;
import me.moonscenty.createattachablegenerator.ModRegistry;
import me.moonscenty.createattachablegenerator.block.AttachableGeneratorBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = CreateAttachableGenerator.MODID, dist = Dist.CLIENT)
public class CreateAttachableGeneratorClient {
    public CreateAttachableGeneratorClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(CreateAttachableGeneratorClient::clientSetup);
        modEventBus.addListener(CreateAttachableGeneratorClient::registerRenderers);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(ModRegistry.ATTACHABLE_GENERATOR_ENTITY.get())
                    .factory((context, be, partialTick) -> new OrientedRotatingVisual<>(context, be, partialTick,
                            Direction.SOUTH, be.getBlockState().getValue(AttachableGeneratorBlock.FACING).getOpposite(),
                            Models.partial(AllPartialModels.SHAFT_HALF)))
                    .skipVanillaRender(be -> true)
                    .apply();

            Item item = ModRegistry.ATTACHABLE_GENERATOR_ITEM.get();
            TooltipModifier.REGISTRY.register(item, TooltipModifier.mapNull(KineticStats.create(item)));
        });
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModRegistry.ATTACHABLE_GENERATOR_ENTITY.get(), AttachableGeneratorRenderer::new);
    }
}
