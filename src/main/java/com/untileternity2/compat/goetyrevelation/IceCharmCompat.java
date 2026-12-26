package com.untileternity2.compat.goetyrevelation;

import com.untileternity2.UntilEternity2;
import com.untileternity2.registry.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IceCharmCompat {
    private static final ResourceLocation ICE_CHARM = new ResourceLocation("goety_revelation", "ice_charm");
    private static final String MODIFIER_NAME = UntilEternity2.MOD_ID + ":ice_charm_focus_damage";

    private IceCharmCompat() {
    }

    @SubscribeEvent
    public static void onCurioAttributes(CurioAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        SlotContext context = event.getSlotContext();
        if (stack.isEmpty() || context.cosmetic() || !"charm".equals(context.identifier())
                || (context.entity() != null && !(context.entity() instanceof Player))
                || !ICE_CHARM.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            return;
        }

        UUID id = UUID.nameUUIDFromBytes((MODIFIER_NAME + "/" + event.getUuid()).getBytes(StandardCharsets.UTF_8));
        event.addModifier(ModAttributes.FOCUS_DAMAGE.get(),
                new AttributeModifier(id, MODIFIER_NAME, 0.25D, AttributeModifier.Operation.MULTIPLY_BASE));
    }
}
