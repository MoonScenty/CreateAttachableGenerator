package me.moonscenty.createattachablegenerator;

import com.mojang.logging.LogUtils;
import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.api.stress.BlockStressValues;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(CreateAttachableGenerator.MODID)
public class CreateAttachableGenerator {
    public static final String MODID = "createattachablegenerator";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateAttachableGenerator(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistry.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modEventBus.addListener(CreateAttachableGenerator::commonSetup);
        modEventBus.addListener(CreateAttachableGenerator::addToCreativeTab);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() ->
                BlockStressValues.IMPACTS.register(ModRegistry.ATTACHABLE_GENERATOR.get(), Config::stressImpact));
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(AllCreativeModeTabs.BASE_CREATIVE_TAB.getKey()))
            event.accept(ModRegistry.ATTACHABLE_GENERATOR_ITEM);
    }
}
