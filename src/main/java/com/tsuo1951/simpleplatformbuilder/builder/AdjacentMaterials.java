package com.tsuo1951.simpleplatformbuilder.builder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/** Resolved once for a working tick or a selection click. Never retain handlers across ticks. */
public final class AdjacentMaterials {
    private final List<IItemHandler> inventories = new ArrayList<>(6);

    public AdjacentMaterials(ServerLevel level, BlockPos machine) {
        for (Direction side : Direction.values()) {
            BlockPos pos = machine.relative(side);
            if (!level.hasChunkAt(pos)) continue;
            BlockEntity neighbor = level.getBlockEntity(pos);
            if (neighbor != null) {
                neighbor.getCapability(ForgeCapabilities.ITEM_HANDLER, side.getOpposite())
                        .ifPresent(handler -> {
                            for (IItemHandler known : inventories) if (known == handler) return;
                            inventories.add(handler);
                        });
            }
        }
    }

    public static boolean supported(Item item) {
        if (!(item instanceof BlockItem blockItem) || item.getClass() != BlockItem.class
                || blockItem.getBlock() instanceof FallingBlock) return false;
        BlockState state = blockItem.getBlock().defaultBlockState();
        return !state.isAir() && !state.hasBlockEntity()
                && state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    public record Stock(Item floor, int floorCount, int borderCount) {}

    // Read only. Use the same first eligible material as start() for automatic selection.
    public Stock stock(Item floor, Item border) {
        long main = 0, edge = 0;
        for (IItemHandler inv : inventories) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty() || stack.hasTag()) continue;
                Item item = stack.getItem();
                if (floor == Items.AIR ? !supported(item) : item != floor && item != border) continue;
                if (!matches(inv.extractItem(i, 1, true), item)) continue;
                if (floor == Items.AIR) floor = item;
                if (item == floor) main += stack.getCount();
                else if (item == border) edge += stack.getCount();
            }
        }
        return new Stock(floor, (int) Math.min(Integer.MAX_VALUE, main),
                (int) Math.min(Integer.MAX_VALUE, edge));
    }

    public List<Item> choices() {
        Set<Item> choices = new LinkedHashSet<>();
        for (IItemHandler inv : inventories) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty() || stack.hasTag() || choices.contains(stack.getItem())) continue;
                if (supported(stack.getItem()) && matches(inv.extractItem(i, 1, true), stack.getItem())) {
                    choices.add(stack.getItem());
                }
            }
        }
        return new ArrayList<>(choices);
    }

    private static boolean matches(ItemStack stack, Item item) {
        return !stack.isEmpty() && stack.is(item) && !stack.hasTag();
    }

    public Source source(Item item) {
        return new Source(item);
    }

    /** One cursor for each material, so a row of blocks doesn't rescan all the empty slots. */
    public final class Source {
        private final Item item;
        private int handlerIndex;
        private int slot;

        private Source(Item item) { this.item = item; }

        public ItemStack take(ServerLevel level, BlockPos origin) {
            while (handlerIndex < inventories.size()) {
                IItemHandler inv = inventories.get(handlerIndex);
                while (slot < inv.getSlots()) {
                    if (matches(inv.getStackInSlot(slot), item)
                            && matches(inv.extractItem(slot, 1, true), item)) {
                        ItemStack taken = inv.extractItem(slot, 1, false);
                        if (matches(taken, item) && taken.getCount() == 1) return taken;
                        refund(level, origin, taken);
                    }
                    slot++;
                }
                slot = 0;
                handlerIndex++;
            }
            return ItemStack.EMPTY;
        }

        public void refund(ServerLevel level, BlockPos origin, ItemStack stack) {
            if (stack.isEmpty()) return;
            IItemHandler inv = inventories.get(handlerIndex);
            ItemStack rest = inv.insertItem(slot, stack, false);
            if (!rest.isEmpty()) rest = ItemHandlerHelper.insertItemStacked(inv, rest, false);
            if (!rest.isEmpty()) {
                Containers.dropItemStack(level, origin.getX() + 0.5, origin.getY() + 1.0,
                        origin.getZ() + 0.5, rest);
            }
        }
    }
}
