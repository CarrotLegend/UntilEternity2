package com.untileternity2.mixin;

import com.untileternity2.compat.cataclysm.GrudgedRingCompat;
import com.untileternity2.compat.curios.CuriosRingEvents;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.mixin.CuriosImplMixinHooks;

@Mixin(CuriosImplMixinHooks.class)
public class CuriosAttributeMixin {
    @Redirect(
            method = "getAttributeModifiers(Ltop/theillusivec4/curios/api/SlotContext;Ljava/util/UUID;Lnet/minecraft/world/item/ItemStack;)Lcom/google/common/collect/Multimap;",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z", ordinal = 0, remap = false),
            require = 1,
            allow = 1,
            remap = false
    )
    private static boolean untileternity2$matchLegacyRing(String nbtSlot, Object identifier,
                                                          SlotContext context, UUID uuid, ItemStack stack) {
        return nbtSlot.equals(identifier) || (CuriosRingEvents.RING.equals(identifier)
                && CuriosRingEvents.LEGACY_RING.equals(nbtSlot) && GrudgedRingCompat.isGrudgedRing(stack));
    }
}
