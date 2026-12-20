package com.untileternity2.item.curio;

import com.untileternity2.data.CharmAbsorption;
import com.untileternity2.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

public enum CharmRules {
    NONE(1.0F, Float.MAX_VALUE, 1.0F),
    SELF_HARMER(0.5F, Float.MAX_VALUE, 1.25F),
    SELF_DESTROYER(1.0F, 1.0F, 1.5F);

    public static final String SLOT = "charm";

    private final float healthFraction;
    private final float healthCap;
    private final float damageMultiplier;

    CharmRules(float healthFraction, float healthCap, float damageMultiplier) {
        this.healthFraction = healthFraction;
        this.healthCap = healthCap;
        this.damageMultiplier = damageMultiplier;
    }

    public float healthLimit(ServerPlayer player) {
        return Math.min(player.getMaxHealth() * healthFraction, healthCap);
    }

    public float damageMultiplier() {
        return damageMultiplier;
    }

    public static CharmRules equipped(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
                .resolve()
                .flatMap(inventory -> inventory.getStacksHandler(SLOT))
                .map(handler -> equipped(handler.getStacks()))
                .orElse(NONE);
    }

    private static CharmRules equipped(IDynamicStackHandler stacks) {
        CharmRules rule = NONE;
        for (int index = 0; index < stacks.getSlots(); index++) {
            ItemStack stack = stacks.getStackInSlot(index);
            if (stack.is(ModItems.SELF_DESTROYER_CHARM.get())) {
                return SELF_DESTROYER;
            }
            if (stack.is(ModItems.SELF_HARMER_CHARM.get())) {
                rule = SELF_HARMER;
            }
        }
        return rule;
    }

    public static void enforce(ServerPlayer player) {
        if (player.isDeadOrDying()) {
            CharmAbsorption.clear(player);
            return;
        }

        CharmRules rule = equipped(player);
        if (rule != SELF_DESTROYER) {
            CharmAbsorption.clear(player);
        }

        float limit = rule.healthLimit(player);
        if (rule != NONE && player.getHealth() > limit) {
            player.setHealth(limit);
        }
    }
}
