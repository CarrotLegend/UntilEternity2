package com.untileternity2.compat.enigmaticdelicacy;

import com.untileternity2.UntilEternity2;
import com.untileternity2.registry.ModAttributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WeaponCharmCompat {
    private static final ResourceLocation WEAPON_CHARM_ID = new ResourceLocation("enigmaticdelicacy", "weapon_charm");
    private static final UUID DAMAGE_MODIFIER_ID = UUID.fromString("B5C97A15-EA9D-AF59-2D89-DED6B4A7B6C0");

    @SubscribeEvent
    public static void onCurioAttributes(CurioAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        SlotContext context = event.getSlotContext();
        if (stack.isEmpty() || context.cosmetic() || !(context.entity() instanceof Player)
                || !WEAPON_CHARM_ID.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) {
            return;
        }

        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("CurioAttributeModifiers", Tag.TAG_LIST)) {
            return;
        }

        for (AttributeModifier modifier : event.getModifiers().get(Attributes.ATTACK_DAMAGE)) {
            if (DAMAGE_MODIFIER_ID.equals(modifier.getId())) {
                if (event.removeModifier(Attributes.ATTACK_DAMAGE, modifier)) {
                    event.addModifier(ModAttributes.ALL_DAMAGE.get(), modifier);
                }
                return;
            }
        }
    }
}
