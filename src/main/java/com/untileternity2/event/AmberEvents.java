package com.untileternity2.event;

import com.untileternity2.UntilEternity2;
import com.untileternity2.item.curio.CharmRules;
import com.untileternity2.registry.ModEffects;
import com.untileternity2.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID)
public class AmberEvents {
    private static final String PROGRESS = UntilEternity2.MOD_ID + ":amber_hits";
    private static final int HITS_PER_LEVEL = 5;
    private static final int MAX_AMPLIFIER = 9;
    private static final int DURATION = 300;

    private static boolean equipped(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(inventory -> inventory.getStacksHandler(CharmRules.SLOT))
                .map(handler -> hasAmber(handler.getStacks()))
                .orElse(false);
    }

    private static boolean hasAmber(IDynamicStackHandler stacks) {
        for (int index = 0; index < stacks.getSlots(); index++) {
            if (stacks.getStackInSlot(index).is(ModItems.TWILIGHT_AMBER.get())) {
                return true;
            }
        }
        return false;
    }

    public static void recordHit(ServerPlayer player) {
        if (!equipped(player)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        int hits = data.getInt(PROGRESS) + 1;
        if (hits < HITS_PER_LEVEL) {
            data.putInt(PROGRESS, hits);
            return;
        }

        data.remove(PROGRESS);
        MobEffect shield = ModEffects.AMBER_SHIELD.get();
        MobEffectInstance current = player.getEffect(shield);
        int amplifier = current == null ? 0 : Math.min(MAX_AMPLIFIER, current.getAmplifier() + 1);
        player.forceAddEffect(new MobEffectInstance(shield, DURATION, amplifier), player);
    }

    public static boolean block(ServerPlayer player, float damage) {
        if (!Float.isFinite(damage) || damage <= 0.0F) {
            return false;
        }
        MobEffect shield = ModEffects.AMBER_SHIELD.get();
        MobEffectInstance current = player.getEffect(shield);
        if (current == null || current.getDuration() == 0) {
            return false;
        }
        if (current.getAmplifier() == 0) {
            return player.removeEffect(shield);
        }
        int amplifier = Math.min(MAX_AMPLIFIER, current.getAmplifier()) - 1;
        player.forceAddEffect(new MobEffectInstance(shield, current.getDuration(), amplifier,
                current.isAmbient(), current.isVisible(), current.showIcon()), null);
        return true;
    }

    public static void clearIfUnequipped(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.contains(PROGRESS) && (player.isDeadOrDying() || !equipped(player))) {
            data.remove(PROGRESS);
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player) {
            clearIfUnequipped(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        CompoundTag data = event.getEntity().getPersistentData();
        data.remove(PROGRESS);
        if (!event.isWasDeath()) {
            int hits = event.getOriginal().getPersistentData().getInt(PROGRESS);
            if (hits > 0 && hits < HITS_PER_LEVEL) {
                data.putInt(PROGRESS, hits);
            }
        }
    }
}
