package com.untileternity2.mixin.focus;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.untileternity2.compat.goety.FocusCast;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = DarkWand.class, remap = false)
public abstract class DarkWandFocusCastMixin {
    @WrapMethod(method = "onUseTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;I)V",
            remap = true, require = 1, allow = 1)
    private void untileternity2$onUseTick(Level level, LivingEntity caster, ItemStack stack, int remaining, Operation<Void> original) {
        ISpell spell = ((DarkWand) (Object) this).getSpell(stack);
        untileternity2$withSpell(level, caster, spell, () -> original.call(level, caster, stack, remaining));
    }

    @WrapMethod(method = "releaseUsing(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V",
            remap = true, require = 1, allow = 1)
    private void untileternity2$releaseUsing(ItemStack stack, Level level, LivingEntity caster, int remaining, Operation<Void> original) {
        ISpell spell = ((DarkWand) (Object) this).getSpell(stack);
        untileternity2$withSpell(level, caster, spell, () -> original.call(stack, level, caster, remaining));
    }

    @WrapMethod(method = "MagicResults(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lcom/Polarice3/Goety/api/magic/ISpell;)V",
            remap = false, require = 1, allow = 1)
    private void untileternity2$magicResults(ItemStack stack, Level level, LivingEntity caster, ISpell spell, Operation<Void> original) {
        untileternity2$withSpell(level, caster, spell, () -> original.call(stack, level, caster, spell));
    }

    @Unique
    private static void untileternity2$withSpell(Level level, LivingEntity caster, ISpell spell, Runnable action) {
        if (level.isClientSide()) {
            action.run();
            return;
        }
        FocusCast.run(spell != null && caster instanceof ServerPlayer player ? player.getUUID() : null, action);
    }
}
