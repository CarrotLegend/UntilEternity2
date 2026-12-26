package com.untileternity2.client.tooltip;

import com.untileternity2.UntilEternity2;
import com.untileternity2.registry.ModAttributes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.text.ParsePosition;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, value = Dist.CLIENT)
public final class FocusDamageTooltip {
    private FocusDamageTooltip() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void format(ItemTooltipEvent event) {
        event.getToolTip().replaceAll(FocusDamageTooltip::formatLine);
    }

    private static Component formatLine(Component line) {
        if (!(line.getContents() instanceof TranslatableContents contents)) {
            return line;
        }
        String key = contents.getKey();
        Object[] args = contents.getArgs();
        if ((!key.equals("attribute.modifier.plus.0") && !key.equals("attribute.modifier.take.0")
                && !key.equals("attribute.modifier.equals.0")) || args.length < 2
                || !(args[1] instanceof Component name) || !(name.getContents() instanceof TranslatableContents attribute)
                || !attribute.getKey().equals(ModAttributes.FOCUS_DAMAGE.get().getDescriptionId())) {
            return line;
        }

        double amount = readAmount(args[0]) * 100.0;
        if (!Double.isFinite(amount)) {
            return line;
        }
        Object[] converted = args.clone();
        converted[0] = ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(amount) + "%";
        MutableComponent result = MutableComponent.create(
                new TranslatableContents(key, contents.getFallback(), converted)).setStyle(line.getStyle());
        line.getSiblings().forEach(result::append);
        return result;
    }

    private static double readAmount(Object argument) {
        if (argument instanceof Number number) {
            return number.doubleValue();
        }
        if (!(argument instanceof String text)) {
            return Double.NaN;
        }
        ParsePosition end = new ParsePosition(0);
        Number number = ItemStack.ATTRIBUTE_MODIFIER_FORMAT.parse(text, end);
        if (number == null || end.getIndex() != text.length()) {
            return Double.NaN;
        }
        return number.doubleValue();
    }
}
