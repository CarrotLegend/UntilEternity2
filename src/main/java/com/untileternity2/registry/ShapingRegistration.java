package com.untileternity2.registry;

import com.untileternity2.UntilEternity2;
import com.untileternity2.block.ShapingAltarBlock;
import com.untileternity2.blockentity.ShapingAltarBlockEntity;
import com.untileternity2.recipe.ShapingRecipe;
import com.untileternity2.recipe.ShapingRecipeSerializer;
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

public class ShapingRegistration {
    private static final String MOD_ID = UntilEternity2.MOD_ID;
    private static final String ALTAR_ID = "shaping_altar";
    private static final String RECIPE_ID = "shaping";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MOD_ID);

    public static final RegistryObject<ShapingAltarBlock> ALTAR =
            BLOCKS.register(ALTAR_ID, ShapingAltarBlock::new);
    public static final RegistryObject<BlockItem> ALTAR_ITEM =
            ITEMS.register(ALTAR_ID, () -> new BlockItem(ALTAR.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<ShapingAltarBlockEntity>> ALTAR_ENTITY =
            BLOCK_ENTITIES.register(ALTAR_ID, () -> BlockEntityType.Builder
                    .of(ShapingAltarBlockEntity::new, ALTAR.get()).build(null));
    public static final RegistryObject<RecipeType<ShapingRecipe>> SHAPING =
            TYPES.register(RECIPE_ID, () -> RecipeType.simple(new ResourceLocation(MOD_ID, RECIPE_ID)));
    public static final RegistryObject<ShapingRecipeSerializer> SHAPING_SERIALIZER =
            SERIALIZERS.register(RECIPE_ID, ShapingRecipeSerializer::new);

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        TYPES.register(bus);
        SERIALIZERS.register(bus);
        bus.addListener(ShapingRegistration::addCreativeItems);
    }

    private static void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabs.FUNCTIONAL_BLOCKS)) {
            event.accept(ALTAR_ITEM);
        }
    }
}
