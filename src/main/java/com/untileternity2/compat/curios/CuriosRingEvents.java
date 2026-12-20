package com.untileternity2.compat.curios;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.untileternity2.compat.cataclysm.GrudgedRingCompat;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotAttribute;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioEquipEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public class CuriosRingEvents {
    public static final String RING = "ring";
    public static final String LEGACY_RING = "rings";

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEquip(CurioEquipEvent event) {
        if (LEGACY_RING.equals(event.getSlotContext().identifier()) && GrudgedRingCompat.isGrudgedRing(event.getStack())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeReloadSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            return;
        }

        for (ServerPlayer player : event.getPlayerList().getPlayers()) {
            CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
                removeAppliedModifiers(player, inventory, LEGACY_RING);
                removeAppliedModifiers(player, inventory, RING);
            });
        }
    }

    private static void removeAppliedModifiers(ServerPlayer player, ICuriosItemHandler inventory, String identifier) {
        ICurioStacksHandler handler = inventory.getCurios().get(identifier);
        if (handler == null) {
            return;
        }

        IDynamicStackHandler stacks = handler.getStacks();
        Multimap<Attribute, AttributeModifier> attributes = LinkedHashMultimap.create();
        Multimap<String, AttributeModifier> slots = LinkedHashMultimap.create();
        for (int index = 0; index < stacks.getSlots(); index++) {
            ItemStack previous = stacks.getPreviousStackInSlot(index);
            if (!GrudgedRingCompat.isGrudgedRing(previous)) {
                continue;
            }

            boolean visible = index < handler.getRenders().size() && handler.getRenders().get(index);
            SlotContext context = new SlotContext(identifier, player, index, false, visible);
            for (Map.Entry<Attribute, AttributeModifier> entry :
                    CuriosApi.getAttributeModifiers(context, CuriosApi.getSlotUuid(context), previous).entries()) {
                if (entry.getKey() instanceof SlotAttribute slot) {
                    slots.put(slot.getIdentifier(), entry.getValue());
                } else {
                    attributes.put(entry.getKey(), entry.getValue());
                }
            }
        }

        player.getAttributes().removeAttributeModifiers(attributes);
        inventory.removeSlotModifiers(slots);
    }
}
