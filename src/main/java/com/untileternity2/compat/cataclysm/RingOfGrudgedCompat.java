package com.untileternity2.compat.cataclysm;

import com.untileternity2.UntilEternity2;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class RingOfGrudgedCompat {
    private static final ResourceLocation RING_ID = new ResourceLocation("cataclysm", "ring_of_grudged");
    private static final ResourceLocation CRITICAL_DAMAGE_ID = new ResourceLocation("cataclysm", "additional_critical_damage");
    private static final String ORIGINAL_SLOT = "rings";
    private static final String TARGET_SLOT = "ring";

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCurioAttributes(CurioAttributeModifierEvent event) {
        SlotContext context = event.getSlotContext();
        ItemStack stack = event.getItemStack();

        if (!TARGET_SLOT.equals(context.identifier()) || context.cosmetic() || stack.isEmpty()) {
            return;
        }

        if (!RING_ID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            return;
        }

        if (stack.getTag() != null && stack.getTag().contains("CurioAttributeModifiers")) {
            return;
        }

        Attribute criticalDamage = ForgeRegistries.ATTRIBUTES.getValue(CRITICAL_DAMAGE_ID);
        if (criticalDamage == null || event.getOriginalModifiers().containsKey(criticalDamage)) {
            return;
        }

        SlotContext originalContext = new SlotContext(ORIGINAL_SLOT, context.entity(), context.index(), context.cosmetic(), context.visible());
        CuriosApi.getCurio(stack).ifPresent(curio -> {
            var modifiers = curio.getAttributeModifiers(originalContext, event.getUuid());
            for (var modifier : modifiers.get(criticalDamage)) {
                event.addModifier(criticalDamage, modifier);
            }
        });
    }
}
