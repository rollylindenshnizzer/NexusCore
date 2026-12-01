package io.github.rollylindenshnizzer.nexuscore.api.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class NexusConfigPreset {
    private final LinkedHashMap<NexusConfigValue<?>, String> overrides = new LinkedHashMap<>();

    private NexusConfigPreset() {
    }

    public static NexusConfigPreset create() {
        return new NexusConfigPreset();
    }

    public <T> NexusConfigPreset set(NexusConfigValue<T> target, T value) {
        overrides.put(Objects.requireNonNull(target, "target"), String.valueOf(Objects.requireNonNull(value, "value")));
        return this;
    }

    boolean apply() {
        for (Map.Entry<NexusConfigValue<?>, String> override : overrides.entrySet()) {
            if (!override.getKey().accepts(override.getValue())) {
                return false;
            }
        }
        overrides.forEach((target, value) -> target.setFromString(value));
        return true;
    }

    boolean onlyTargets(Map<String, NexusConfigValue<?>> entries) {
        return overrides.entrySet().stream().allMatch(entry -> entries.get(entry.getKey().path()) == entry.getKey() && !entry.getKey().hasPresets() && entry.getKey().accepts(entry.getValue()));
    }
}
