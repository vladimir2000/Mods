package ru.scpfoundation.scpmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import ru.scpfoundation.scpmod.init.SCPBlockEntities;
import ru.scpfoundation.scpmod.init.SCPBlocks;
import ru.scpfoundation.scpmod.init.SCPEntities;
import ru.scpfoundation.scpmod.init.SCPItems;
import ru.scpfoundation.scpmod.worldgen.SCPFeatures;

/**
 * SCP: Containment Breach — мод на Forge для Minecraft 26.3 (1.20.1).
 * 13 SCP-объектов с уникальными моделями и поведением,
 * камеры содержания и ключ-карты 5 уровней.
 */
@Mod(SCPMod.MODID)
public class SCPMod {
    public static final String MODID = "scpmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SCPMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        SCPItems.register(bus);          // предметы, ключ-карты, креативная вкладка
        SCPBlocks.BLOCKS.register(bus);  // блоки комплекса
        SCPBlockEntities.BLOCK_ENTITIES.register(bus);
        SCPEntities.ENTITIES.register(bus);   // типы сущностей (13 SCP)
        SCPEntities.SPAWN_EGGS_REG.register(bus);
        SCPFeatures.register(bus);       // генерация комплекса содержания

        LOGGER.info("[SCP] Secure. Contain. Protect.");
    }
}
