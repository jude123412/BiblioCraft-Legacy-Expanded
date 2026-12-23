package com.github.minecraftschurlimods.bibliocraft.util.block;

import com.github.minecraftschurlimods.bibliocraft.util.BCUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Abstract superclass for rotatable entity blocks that have in-world
 * interactions.
 */
public abstract class BCFacingInteractibleBlock extends BCFacingEntityBlock
{
    public BCFacingInteractibleBlock(Properties properties)
    {
        super(properties);
    }

    /**
     * Determines what slot a player is currently considered to be looking at.
     *
     * @param state
     *            The state of the block.
     * @param hit
     *            The hit result of the player looking at the block.
     * @return The slot the player is currently looking at, or -1 if they are not
     *         looking at a slot.
     */
    public abstract int lookingAtSlot(BlockState state, BlockHitResult hit);

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (level.isClientSide())
            return InteractionResult.SUCCESS;
        if (!canAccessFromDirection(state, hit.getDirection()))
            return super.use(state, level, pos, player, hand, hit);
        int slot = lookingAtSlot(state, hit);
        if (slot != -1)
        {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof BCBlockEntity bcbe)
            {
                ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);

                if (bcbe.getLockKey() != null && !BaseContainerBlockEntity.canUnlock(player, bcbe.getLockKey(), BCUtil.getNameAtPos(level, pos)))
                    return InteractionResult.CONSUME;

                ItemStack slotStack = bcbe.getItem(slot);

                // Empty hand: only take slot contents when sneaking
                if (stack.isEmpty())
                {
                    if (player.isShiftKeyDown() && !slotStack.isEmpty())
                    {
                        player.setItemInHand(InteractionHand.MAIN_HAND, slotStack.copy());
                        bcbe.setItem(slot, ItemStack.EMPTY);
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F, 1.2F);
                        return InteractionResult.SUCCESS;
                    }

                    return InteractionResult.PASS;
                }

                // Empty slot: insert held stack unless sneaking
                if (slotStack.isEmpty())
                {
                    if (!player.isShiftKeyDown() && bcbe.canPlaceItem(slot, stack))
                    {
                        bcbe.setItem(slot, stack.copy());
                        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F, 0.8F);
                        return InteractionResult.SUCCESS;
                    }

                    return InteractionResult.PASS;
                }

                // Matching items: transfer between stacks
                if (ItemStack.isSameItemSameTags(stack, slotStack))
                {
                    if (player.isShiftKeyDown())
                    {
                        // Shift + right-click: refill player's hand from slot
                        int amount = Math.min(stack.getMaxStackSize() - stack.getCount(), slotStack.getCount());

                        if (amount > 0)
                        {
                            stack.grow(amount);
                            slotStack.shrink(amount);
                            bcbe.setChanged();
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F, 1.2F);
                            return InteractionResult.SUCCESS;
                        }
                    } else if (bcbe.canPlaceItem(slot, stack))
                    {
                        // Right-click: insert items from hand into slot
                        int amount = Math.min(slotStack.getMaxStackSize() - slotStack.getCount(), stack.getCount());

                        if (amount > 0)
                        {
                            slotStack.grow(amount);
                            stack.shrink(amount);
                            bcbe.setChanged();
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.2F, 0.8F);
                            return InteractionResult.SUCCESS;
                        }
                    }

                    return InteractionResult.CONSUME;
                }

                // Different items: swap stacks unless sneaking
                if (!player.isShiftKeyDown() && bcbe.canPlaceItem(slot, stack))
                {
                    bcbe.setItem(slot, stack.copy());
                    player.setItemInHand(InteractionHand.MAIN_HAND, slotStack.copy());
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return super.use(state, level, pos, player, hand, hit);
    }

    /**
     * @param state
     *            The state to check.
     * @param direction
     *            The direction to check.
     * @return Whether the player can access this block's inventory from the given
     *         direction.
     */
    public boolean canAccessFromDirection(BlockState state, Direction direction)
    {
        Direction facing = state.getValue(FACING);
        return facing == direction || facing == direction.getOpposite();
    }
}
