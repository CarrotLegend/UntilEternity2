package com.untileternity2.registry;

import com.untileternity2.UntilEternity2;
import com.untileternity2.block.InfusionBlock;
import com.untileternity2.blockentity.InfusionBlockEntity;
import com.untileternity2.recipe.InfusionRecipe;
import com.untileternity2.recipe.InfusionRecipeSerializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class InfusionRegistration {
    private static final String MOD_ID = UntilEternity2.MOD_ID;
    private static final String ALTAR_ID = "infusion_altar";
    private static final String PEDESTAL_ID = "infusion_pedestal";
    private static final String RECIPE_ID = "infusion";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);

    public static final RegistryObject<InfusionBlock> ALTAR = BLOCKS.register(ALTAR_ID, () -> new InfusionBlock(true));
    public static final RegistryObject<InfusionBlock> PEDESTAL = BLOCKS.register(PEDESTAL_ID, () -> new InfusionBlock(false));
    public static final RegistryObject<BlockItem> ALTAR_ITEM =
            ITEMS.register(ALTAR_ID, () -> new BlockItem(ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<BlockItem> PEDESTAL_ITEM =
            ITEMS.register(PEDESTAL_ID, () -> new BlockItem(PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<InfusionBlockEntity>> DISPLAY =
            ENTITIES.register("infusion_display", () -> BlockEntityType.Builder
                    .of(InfusionBlockEntity::new, ALTAR.get(), PEDESTAL.get()).build(null));
    public static final RegistryObject<RecipeType<InfusionRecipe>> INFUSION =
            TYPES.register(RECIPE_ID, () -> RecipeType.simple(new ResourceLocation(MOD_ID, RECIPE_ID)));
    public static final RegistryObject<InfusionRecipeSerializer> SERIALIZER =
            SERIALIZERS.register(RECIPE_ID, InfusionRecipeSerializer::new);

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        bus.addListener(InfusionRegistration::addCreativeItems);
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(PEDESTAL_ITEM);
            event.accept(ALTAR_ITEM);
        }
    }
}
