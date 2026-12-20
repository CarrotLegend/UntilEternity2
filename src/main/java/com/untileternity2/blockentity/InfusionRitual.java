package com.untileternity2.blockentity;

import com.untileternity2.recipe.InfusionRecipe;
import com.untileternity2.registry.InfusionRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

class InfusionRitual {
    static boolean complete(ServerLevel level, InfusionBlockEntity altar, Player player) {
        List<InfusionBlockEntity> sources = new ArrayList<>();
        sources.add(altar);
        BlockPos center = altar.getBlockPos();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
            if (pos.equals(center) || level.isOutsideBuildHeight(pos)) {
                continue;
            }
            if (!level.hasChunkAt(pos)) {
                return false;
            }
            if (!level.getBlockState(pos).is(InfusionRegistration.PEDESTAL.get())) {
                continue;
            }
            if (!(level.getBlockEntity(pos) instanceof InfusionBlockEntity pedestal) || pedestal.isRemoved()) {
                return false;
            }
            if (!pedestal.displayedItem().isEmpty()) {
                sources.add(pedestal);
            }
        }

        if (sources.size() == 1) {
            return false;
        }

        SimpleContainer snapshot = new SimpleContainer(sources.stream()
                .map(source -> source.displayedItem().copy()).toArray(ItemStack[]::new));
        InfusionRecipe recipe = level.getRecipeManager()
                .getRecipeFor(InfusionRegistration.INFUSION.get(), snapshot, level).orElse(null);
        if (recipe == null) {
            return false;
        }

        ItemStack output = recipe.assemble(snapshot, level.registryAccess());
        if (output.isEmpty()) {
            return false;
        }
        List<ItemStack> remainders = recipe.getRemainingItems(snapshot);
        for (int i = 0; i < sources.size(); i++) {
            InfusionBlockEntity source = sources.get(i);
            BlockPos pos = source.getBlockPos();
            if (source.isRemoved() || !level.hasChunkAt(pos) || level.getBlockEntity(pos) != source
                    || !ItemStack.matches(snapshot.getItem(i), source.displayedItem())) {
                return false;
            }
        }

        for (InfusionBlockEntity source : sources) {
            source.removeItem();
        }
        for (InfusionBlockEntity source : sources) {
            source.sync(level);
        }
        altar.flash(level);
        ItemHandlerHelper.giveItemToPlayer(player, output);
        for (ItemStack stack : remainders) {
            if (!stack.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, stack);
            }
        }
        return true;
    }
}
