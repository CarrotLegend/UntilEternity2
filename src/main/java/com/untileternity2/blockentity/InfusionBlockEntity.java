package com.untileternity2.blockentity;

import com.untileternity2.registry.InfusionRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemHandlerHelper;

public class InfusionBlockEntity extends BlockEntity {
    private static final String ITEM_KEY = "InfusionItem";
    private static final int BEAM_EVENT = 1;
    private ItemStack item = ItemStack.EMPTY;
    private long beamStart = -1L;

    public InfusionBlockEntity(BlockPos pos, BlockState state) {
        super(InfusionRegistration.DISPLAY.get(), pos, state);
    }

    public void place(Player player, ItemStack held) {
        if (!(level instanceof ServerLevel server) || isRemoved() || held.isEmpty() || !item.isEmpty()) {
            return;
        }

        item = held.copyWithCount(1);
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        if (getBlockState().is(InfusionRegistration.ALTAR.get()) && InfusionRitual.complete(server, this, player)) {
            return;
        }
        sync(server);
    }

    public void take(Player player) {
        if (!(level instanceof ServerLevel server) || isRemoved() || item.isEmpty()) {
            return;
        }

        ItemStack returned = removeItem();
        sync(server);
        ItemHandlerHelper.giveItemToPlayer(player, returned);
    }

    public void dropContents() {
        if (level instanceof ServerLevel server && !item.isEmpty()) {
            Block.popResource(server, worldPosition, removeItem());
        }
    }

    ItemStack removeItem() {
        ItemStack removed = item;
        item = ItemStack.EMPTY;
        return removed;
    }

    void sync(ServerLevel server) {
        setChanged();
        BlockState state = getBlockState();
        server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    void flash(ServerLevel server) {
        server.blockEvent(worldPosition, getBlockState().getBlock(), BEAM_EVENT, 0);
    }

    @Override
    public boolean triggerEvent(int id, int data) {
        if (id != BEAM_EVENT) {
            return super.triggerEvent(id, data);
        }

        if (!getBlockState().is(InfusionRegistration.ALTAR.get())) {
            return false;
        }
        if (level != null && level.isClientSide) {
            beamStart = level.getGameTime();
        }
        return true;
    }

    public ItemStack displayedItem() {
        return item;
    }

    public long beamStart() {
        return beamStart;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!item.isEmpty()) {
            tag.put(ITEM_KEY, item.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        item = tag.contains(ITEM_KEY, Tag.TAG_COMPOUND) ? ItemStack.of(tag.getCompound(ITEM_KEY)) : ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = saveWithoutMetadata();
        if (item.isEmpty()) {
            tag.putBoolean("InfusionEmpty", true);
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.35, 0.0, 0.35).expandTowards(0.0, 2.5, 0.0);
    }
}
