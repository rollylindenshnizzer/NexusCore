package io.github.rollylindenshnizzer.nexuscore.api.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class NexusConfigObjectValue {
    private final JsonObject defaultValue;
    private JsonObject value;

    NexusConfigObjectValue(JsonObject defaults) {
        defaultValue = defaults.deepCopy();
        value = defaultValue.deepCopy();
    }

    public synchronized JsonObject get() {
        return value.deepCopy();
    }

    public synchronized void set(JsonObject next) {
        value = next.deepCopy();
    }

    public synchronized void reset() {
        value = defaultValue.deepCopy();
    }

    synchronized void read(JsonElement element) {
        if (element != null && element.isJsonObject()) {
            value = element.getAsJsonObject().deepCopy();
        }
    }

    synchronized JsonObject toJson() {
        return value.deepCopy();
    }
}
