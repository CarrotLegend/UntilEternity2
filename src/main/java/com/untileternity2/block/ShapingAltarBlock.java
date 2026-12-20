package com.untileternity2.block;

import com.untileternity2.UntilEternity2;
import com.untileternity2.blockentity.ShapingAltarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UntilEternity2.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ShapingAltarBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 13, 16),
            Block.box(0, 13, 0, 4, 15, 4),
            Block.box(12, 13, 0, 16, 15, 4),
            Block.box(0, 13, 12, 4, 15, 16),
            Block.box(12, 13, 12, 16, 15, 16));

    public ShapingAltarBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                .strength(3.5F, 6.0F).sound(SoundType.DEEPSLATE).noOcclusion()
                .pushReaction(PushReaction.BLOCK));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getUseBlock() == Event.Result.DENY
                || event.getEntity().isSpectator()) {
            return;
        }

        if (!(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ShapingAltarBlock)) {
            return;
        }

        if (event.getEntity().isShiftKeyDown()) {
            event.setUseBlock(Event.Result.ALLOW);
        }

        event.setUseItem(Event.Result.DENY);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ShapingAltarBlockEntity altar) {
            ItemStack held = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) {
                altar.takeLast(player);
            } else if (held.isEmpty()) {
                altar.craft(player);
            } else {
                altar.insert(player, held);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShapingAltarBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState nextState, boolean moving) {
        if (!state.is(nextState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof ShapingAltarBlockEntity altar) {
            altar.dropContents();
        }

        super.onRemove(state, level, pos, nextState, moving);
    }
}
