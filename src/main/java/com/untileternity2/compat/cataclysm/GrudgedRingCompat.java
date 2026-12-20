package com.untileternity2.compat.cataclysm;

import com.github.L_Ender.cataclysm.init.ModAttribute;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.untileternity2.compat.curios.CuriosRingEvents;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class GrudgedRingCompat implements ICurioItem {
    private final ICurioItem original;

    private GrudgedRingCompat(ICurioItem original) {
        this.original = original;
    }

    public static void register() {
        Item item = ModItems.RING_OF_GRUDGED.get();
        if (!(item instanceof ICurioItem original)) {
            throw new IllegalStateException("Cataclysm ring_of_grudged does not implement ICurioItem");
        }

        CuriosApi.registerCurio(item, new GrudgedRingCompat(original));
    }

    public static boolean isGrudgedRing(ItemStack stack) {
        return stack.is(ModItems.RING_OF_GRUDGED.get());
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        return original.canEquipFromUse(context, stack);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return !CuriosRingEvents.LEGACY_RING.equals(context.identifier()) && original.canEquip(context, stack);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(SlotContext context, UUID uuid, ItemStack stack) {
        if (!CuriosRingEvents.RING.equals(context.identifier())) {
            return original.getAttributeModifiers(context, uuid, stack);
        }

        SlotContext originalContext = new SlotContext(CuriosRingEvents.LEGACY_RING, context.entity(),
                context.index(), context.cosmetic(), context.visible());
        Attribute criticalDamage = ModAttribute.ADDITIONAL_CRITICAL_DAMAGE.get();
        Multimap<Attribute, AttributeModifier> modifiers = LinkedHashMultimap.create();

        for (Map.Entry<Attribute, AttributeModifier> entry :
                original.getAttributeModifiers(originalContext, uuid, stack).entries()) {
            AttributeModifier modifier = entry.getValue();
            if (entry.getKey() == criticalDamage) {
                modifier = new AttributeModifier(uuid, modifier.getName(), modifier.getAmount(), modifier.getOperation());
            }
            modifiers.put(entry.getKey(), modifier);
        }

        return modifiers;
    }
}
