package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class NexusFoodHistory {
    private final List<ResourceLocation> recent = new ArrayList<>();

    public boolean recordDistinct(ResourceLocation foodId, int requiredCount) {
        if (requiredCount < 1) {
            throw new IllegalArgumentException("requiredCount must be positive");
        }
        int repeatedAt = recent.indexOf(foodId);
        if (repeatedAt >= 0) {
            recent.subList(0, repeatedAt + 1).clear();
        }
        recent.add(foodId);
        if (recent.size() >= requiredCount) {
            recent.clear();
            return true;
        }
        return false;
    }

    public void clear() {
        recent.clear();
    }

    public List<ResourceLocation> recent() {
        return List.copyOf(recent);
    }

    public void save(CompoundTag tag, String key) {
        ListTag list = new ListTag();
        for (ResourceLocation id : recent) {
            list.add(StringTag.valueOf(id.toString()));
        }
        tag.put(key, list);
    }

    public void load(CompoundTag tag, String key, int maximumCount) {
        recent.clear();
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size() && recent.size() < maximumCount; i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getString(i));
            if (id != null && !recent.contains(id)) {
                recent.add(id);
            }
        }
    }
}
