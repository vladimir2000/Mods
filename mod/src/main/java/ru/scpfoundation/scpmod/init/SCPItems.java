package ru.scpfoundation.scpmod.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.scpfoundation.scpmod.SCPMod;
import ru.scpfoundation.scpmod.item.KeycardItem;

import java.util.List;

/**
 * Предметы мода: ключ-карты 5 уровней + предметы блоков + креативная вкладка.
 */
public class SCPItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SCPMod.MODID);

    // Ключ-карты 5 уровней (I..V). Уровень определяет, какие двери открываются.
    public static final RegistryObject<Item> KEYCARD_1 = ITEMS.register("keycard_1",
            () -> new KeycardItem(1, keyProps()));
    public static final RegistryObject<Item> KEYCARD_2 = ITEMS.register("keycard_2",
            () -> new KeycardItem(2, keyProps()));
    public static final RegistryObject<Item> KEYCARD_3 = ITEMS.register("keycard_3",
            () -> new KeycardItem(3, keyProps()));
    public static final RegistryObject<Item> KEYCARD_4 = ITEMS.register("keycard_4",
            () -> new KeycardItem(4, keyProps()));
    public static final RegistryObject<Item> KEYCARD_5 = ITEMS.register("keycard_5",
            () -> new KeycardItem(5, keyProps()));

    // Предметы для блоков
    public static final RegistryObject<Item> SCP_CONTAINER = ITEMS.register("scp_container",
            () -> new BlockItem(SCPBlocks.SCP_CONTAINER.get(), blockProps()));
    public static final RegistryObject<Item> HEAVY_CONTAINMENT_DOOR = ITEMS.register("heavy_containment_door",
            () -> new BlockItem(SCPBlocks.HEAVY_CONTAINMENT_DOOR.get(), blockProps()));
    public static final RegistryObject<Item> LIGHT_CONTAINMENT_DOOR = ITEMS.register("light_containment_door",
            () -> new BlockItem(SCPBlocks.LIGHT_CONTAINMENT_DOOR.get(), blockProps()));
    public static final RegistryObject<Item> KEYCARD_READER = ITEMS.register("keycard_reader",
            () -> new BlockItem(SCPBlocks.KEYCARD_READER.get(), blockProps()));
    public static final RegistryObject<Item> WALL_TILE = ITEMS.register("wall_tile",
            () -> new BlockItem(SCPBlocks.WALL_TILE.get(), blockProps()));
    public static final RegistryObject<Item> STEEL_FLOOR = ITEMS.register("steel_floor",
            () -> new BlockItem(SCPBlocks.STEEL_FLOOR.get(), blockProps()));
    public static final RegistryObject<Item> ALERT_LAMP = ITEMS.register("alert_lamp",
            () -> new BlockItem(SCPBlocks.ALERT_LAMP.get(), blockProps()));

    private static Item.Properties keyProps() {
        return new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON);
    }

    private static Item.Properties blockProps() {
        return new Item.Properties();
    }

    // ---------- Креативная вкладка "SCP Foundation" ----------
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SCPMod.MODID);

    public static final RegistryObject<CreativeModeTab> SCP_TAB = TABS.register("scp_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.scpmod"))
                    .icon(() -> new ItemStack(KEYCARD_3.get()))
                    .displayItems((params, output) -> {
                        output.accept(new ItemStack(KEYCARD_1.get()));
                        output.accept(new ItemStack(KEYCARD_2.get()));
                        output.accept(new ItemStack(KEYCARD_3.get()));
                        output.accept(new ItemStack(KEYCARD_4.get()));
                        output.accept(new ItemStack(KEYCARD_5.get()));
                        output.accept(new ItemStack(SCPBlocks.SCP_CONTAINER.get()));
                        output.accept(new ItemStack(SCPBlocks.HEAVY_CONTAINMENT_DOOR.get()));
                        output.accept(new ItemStack(SCPBlocks.LIGHT_CONTAINMENT_DOOR.get()));
                        output.accept(new ItemStack(SCPBlocks.KEYCARD_READER.get()));
                        output.accept(new ItemStack(SCPBlocks.WALL_TILE.get()));
                        output.accept(new ItemStack(SCPBlocks.STEEL_FLOOR.get()));
                        output.accept(new ItemStack(SCPBlocks.ALERT_LAMP.get()));
                        SCPEntities.SPAWN_EGGS.values().forEach(egg -> output.accept(new ItemStack(egg)));
                    })
                    .build());

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
