package io.github.rollylindenshnizzer.nexuscore.api.inventory;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;

public final class NexusItemTransactions {
    private NexusItemTransactions() {
    }

    public static List<ItemStack> snapshot(List<ItemStack> slots) {
        return slots.stream().map(ItemStack::copy).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public static int count(List<ItemStack> slots, ItemStack example, IntPredicate allowed) {
        int count = 0;
        for (int i = 0; i < slots.size(); i++) {
            if (allowed.test(i) && ItemStack.isSameItemSameComponents(slots.get(i), example))
                count += slots.get(i).getCount();
        }
        return count;
    }

    public static boolean remove(List<ItemStack> slots, ItemStack example, int amount, IntPredicate allowed) {
        if (amount < 0 || count(slots, example, allowed) < amount) return false;
        for (int i = 0; i < slots.size() && amount > 0; i++) {
            ItemStack current = slots.get(i);
            if (!allowed.test(i) || !ItemStack.isSameItemSameComponents(current, example)) continue;
            int removed = Math.min(amount, current.getCount());
            current.shrink(removed);
            if (current.isEmpty()) slots.set(i, ItemStack.EMPTY);
            amount -= removed;
        }
        return true;
    }

    public static boolean insert(List<ItemStack> slots, ItemStack offered, int quantity, IntPredicate allowed, int slotLimit) {
        if (quantity < 0) return false;
        if (quantity == 0) return true;
        if (offered.isEmpty() || slotLimit <= 0) return false;
        List<ItemStack> staged = snapshot(slots);
        for (int pass = 0; pass < 2 && quantity > 0; pass++) {
            for (int i = 0; i < staged.size() && quantity > 0; i++) {
                if (!allowed.test(i)) continue;
                ItemStack current = staged.get(i);
                if (pass == 0 && (current.isEmpty() || !ItemStack.isSameItemSameComponents(current, offered))) continue;
                if (pass == 1 && !current.isEmpty()) continue;
                int limit = Math.min(offered.getMaxStackSize(), slotLimit);
                int free = limit - current.getCount();
                if (free <= 0) continue;
                int inserted = Math.min(quantity, free);
                staged.set(i, current.isEmpty() ? offered.copyWithCount(inserted) : current.copyWithCount(current.getCount() + inserted));
                quantity -= inserted;
            }
        }
        if (quantity != 0) return false;
        for (int i = 0; i < slots.size(); i++) slots.set(i, staged.get(i));
        return true;
    }
}
