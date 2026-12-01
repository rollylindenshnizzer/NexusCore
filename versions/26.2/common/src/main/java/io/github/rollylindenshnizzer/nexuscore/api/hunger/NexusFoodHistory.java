package io.github.rollylindenshnizzer.nexuscore.api.hunger;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class NexusFoodHistory {
    private final List<Identifier> recent = new ArrayList<>();

    public boolean recordDistinct(Identifier foodId, int requiredCount) {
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

    public List<Identifier> recent() {
        return List.copyOf(recent);
    }

    public void save(ValueOutput tag, String key) {
        tag.store(key, Codec.STRING.listOf(), recent.stream().map(Identifier::toString).toList());
    }

    public void load(ValueInput tag, String key, int maximumCount) {
        recent.clear();
        List<String> list = tag.read(key, Codec.STRING.listOf()).orElse(List.of());
        for (int i = 0; i < list.size() && recent.size() < maximumCount; i++) {
            Identifier id = Identifier.tryParse(list.get(i));
            if (id != null && !recent.contains(id)) {
                recent.add(id);
            }
        }
    }
}
