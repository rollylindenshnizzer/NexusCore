package io.github.rollylindenshnizzer.nexuscore.api.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class NexusItemSelector implements Predicate<ItemStack> {
    private final Set<Identifier> includedItems = ConcurrentHashMap.newKeySet();
    private final Set<Identifier> excludedItems = ConcurrentHashMap.newKeySet();
    private final Set<TagKey<Item>> includedTags = ConcurrentHashMap.newKeySet();
    private final Set<TagKey<Item>> excludedTags = ConcurrentHashMap.newKeySet();
    private volatile Predicate<ItemStack> fallback = stack -> false;

    public NexusItemSelector includeItem(Identifier id) {
        includedItems.add(Objects.requireNonNull(id));
        return this;
    }

    public NexusItemSelector excludeItem(Identifier id) {
        excludedItems.add(Objects.requireNonNull(id));
        return this;
    }

    public NexusItemSelector includeTag(Identifier id) {
        includedTags.add(TagKey.create(Registries.ITEM, Objects.requireNonNull(id)));
        return this;
    }

    public NexusItemSelector excludeTag(Identifier id) {
        excludedTags.add(TagKey.create(Registries.ITEM, Objects.requireNonNull(id)));
        return this;
    }

    public NexusItemSelector fallback(Predicate<ItemStack> predicate) {
        fallback = Objects.requireNonNull(predicate);
        return this;
    }

    public NexusItemSelector removeIncludedItem(Identifier id) {
        includedItems.remove(id);
        return this;
    }

    public NexusItemSelector removeExcludedItem(Identifier id) {
        excludedItems.remove(id);
        return this;
    }

    public NexusItemSelector removeIncludedTag(Identifier id) {
        includedTags.remove(TagKey.create(Registries.ITEM, id));
        return this;
    }

    public NexusItemSelector removeExcludedTag(Identifier id) {
        excludedTags.remove(TagKey.create(Registries.ITEM, id));
        return this;
    }

    @Override
    public boolean test(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (excludedItems.contains(itemId) || matches(stack, excludedTags)) {
            return false;
        }
        return includedItems.contains(itemId) || matches(stack, includedTags) || fallback.test(stack);
    }

    private static boolean matches(ItemStack stack, Set<TagKey<Item>> tags) {
        for (TagKey<Item> tag : tags) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }
}
