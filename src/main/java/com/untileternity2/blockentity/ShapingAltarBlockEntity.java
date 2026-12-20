package com.untileternity2.blockentity;

import com.untileternity2.recipe.ShapingRecipe;
import com.untileternity2.registry.ShapingRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

public class ShapingAltarBlockEntity extends BlockEntity {
    private static final String INPUTS_KEY = "ShapingInputs";
    private static final int CRAFT_EVENT = 1;
    private final List<ItemStack> inputs = new ArrayList<>(ShapingRecipe.MAX_INPUTS);
    private long beamStartTick = -1L;

    public ShapingAltarBlockEntity(BlockPos pos, BlockState state) {
        super(ShapingRegistration.ALTAR_ENTITY.get(), pos, state);
    }

    public void insert(Player player, ItemStack held) {
        if (!(level instanceof ServerLevel server) || held.isEmpty() || inputs.size() >= ShapingRecipe.MAX_INPUTS) {
            return;
        }

        inputs.add(held.copyWithCount(1));
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        sync(server);
    }

    public void takeLast(Player player) {
        if (!(level instanceof ServerLevel server) || inputs.isEmpty()) {
            return;
        }

        ItemStack returned = inputs.remove(inputs.size() - 1);
        sync(server);
        ItemHandlerHelper.giveItemToPlayer(player, returned);
    }

    public void craft(Player player) {
        if (!(level instanceof ServerLevel server) || inputs.isEmpty()) {
            return;
        }

        SimpleContainer snapshot = new SimpleContainer(inputs.stream().map(ItemStack::copy).toArray(ItemStack[]::new));
        ShapingRecipe recipe = server.getRecipeManager()
                .getRecipeFor(ShapingRegistration.SHAPING.get(), snapshot, server).orElse(null);
        if (recipe == null) {
            return;
        }

        ItemStack output = recipe.assemble(snapshot, server.registryAccess());
        if (output.isEmpty()) {
            return;
        }

        List<ItemStack> remaining = recipe.getRemainingItems(snapshot);
        inputs.clear();
        sync(server);
        server.blockEvent(worldPosition, getBlockState().getBlock(), CRAFT_EVENT, 0);
        ItemHandlerHelper.giveItemToPlayer(player, output);
        for (ItemStack stack : remaining) {
            if (!stack.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, stack);
            }
        }
    }

    public void dropContents() {
        if (!(level instanceof ServerLevel server) || inputs.isEmpty()) {
            return;
        }

        List<ItemStack> dropped = List.copyOf(inputs);
        inputs.clear();
        for (ItemStack stack : dropped) {
            Block.popResource(server, worldPosition, stack);
        }
    }

    private void sync(ServerLevel server) {
        setChanged();
        BlockState state = getBlockState();
        server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ListTag list = new ListTag();
        for (ItemStack stack : inputs) {
            list.add(stack.save(new CompoundTag()));
        }
        tag.put(INPUTS_KEY, list);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inputs.clear();
        ListTag list = tag.getList(INPUTS_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.of(list.getCompound(i));
            if (!stack.isEmpty()) {
                inputs.add(stack);
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean triggerEvent(int id, int data) {
        if (id != CRAFT_EVENT) {
            return super.triggerEvent(id, data);
        }

        if (level != null && level.isClientSide) {
            beamStartTick = level.getGameTime();
        }
        return true;
    }

    public int inputCount() {
        return inputs.size();
    }

    public ItemStack displayedItem(int index) {
        return inputs.get(index);
    }

    public long beamStartTick() {
        return beamStartTick;
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(0.25, 0.0, 0.25).expandTowards(0.0, 2.0, 0.0);
    }
}
