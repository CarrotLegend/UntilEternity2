package com.untileternity2.registry;

import com.untileternity2.UntilEternity2;
import com.untileternity2.item.curio.CharmItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, UntilEternity2.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, UntilEternity2.MOD_ID);
    public static final RegistryObject<Item> LIFE_CAST_PLATE = ITEMS.register("life_cast_plate",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CRUELTY_CAST_PLATE = ITEMS.register("cruelty_cast_plate",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> SELF_HARMER_CHARM = ITEMS.register("self_harmer_charm",
            () -> new CharmItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SELF_DESTROYER_CHARM = ITEMS.register("self_destroyer_charm",
            () -> new CharmItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    private static final RegistryObject<CreativeModeTab> MAIN_TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.untileternity2.main"))
            .icon(() -> new ItemStack(SELF_DESTROYER_CHARM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ShapingRegistration.ALTAR_ITEM.get());
                output.accept(InfusionRegistration.ALTAR_ITEM.get());
                output.accept(InfusionRegistration.PEDESTAL_ITEM.get());
                for (RegistryObject<Item> item : ITEMS.getEntries()) {
                    output.accept(item.get());
                }
            })
            .build());

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(ModItems::addCreativeItems);
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.INGREDIENTS)) {
            event.accept(LIFE_CAST_PLATE.get());
            event.accept(CRUELTY_CAST_PLATE.get());
        }
        if (event.getTabKey().equals(CreativeModeTabs.TOOLS_AND_UTILITIES)) {
            event.accept(SELF_HARMER_CHARM.get());
            event.accept(SELF_DESTROYER_CHARM.get());
        }
    }
}
