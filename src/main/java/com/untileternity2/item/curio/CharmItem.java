package com.untileternity2.item.curio;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class CharmItem extends Item implements ICurioItem {
    public CharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(getDescriptionId(stack) + ".tooltip").withStyle(ChatFormatting.GOLD));
    }

    @Override
    public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
        update(context);
    }

    @Override
    public void onUnequip(SlotContext context, ItemStack replacement, ItemStack stack) {
        update(context);
    }

    private static void update(SlotContext context) {
        if (!context.cosmetic() && CharmRules.SLOT.equals(context.identifier())
                && context.entity() instanceof ServerPlayer player) {
            CharmRules.enforce(player);
        }
    }
}
