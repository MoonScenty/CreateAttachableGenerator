package me.moonscenty.createattachablegenerator;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(CreateAttachableGenerator.MODID)
public class CreateAttachableGenerator {
    public static final String MODID = "createattachablegenerator";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateAttachableGenerator(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Create: Attachable Generator {}", modContainer.getModInfo().getVersion());
    }
}
