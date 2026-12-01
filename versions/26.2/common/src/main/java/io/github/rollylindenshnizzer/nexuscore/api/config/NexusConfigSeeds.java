package io.github.rollylindenshnizzer.nexuscore.api.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

public final class NexusConfigSeeds {
    private NexusConfigSeeds() {
    }

    public static JsonObject bundledObject(Class<?> anchor, String resource) {
        try (InputStream input = anchor.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Missing bundled config resource " + resource);
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) {
                    throw new IllegalArgumentException("Config resource root must be an object: " + resource);
                }
                return parsed.getAsJsonObject();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load bundled config " + resource, exception);
        }
    }

    public static JsonObject bundledWithLegacy(Class<?> anchor, String resource, Path legacyPath, Collection<String> rootKeys, Collection<String> mergedObjects) throws IOException {
        JsonObject result = bundledObject(anchor, resource);
        if (!Files.isRegularFile(legacyPath)) {
            return result;
        }
        try (Reader reader = Files.newBufferedReader(legacyPath, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (!parsed.isJsonObject()) {
                return result;
            }
            JsonObject legacy = parsed.getAsJsonObject();
            for (String key : rootKeys) {
                if (legacy.has(key)) {
                    result.add(key, legacy.get(key).deepCopy());
                }
            }
            for (String key : mergedObjects) {
                JsonObject target = result.has(key) && result.get(key).isJsonObject() ? result.getAsJsonObject(key) : new JsonObject();
                if (legacy.has(key) && legacy.get(key).isJsonObject()) {
                    for (var entry : legacy.getAsJsonObject(key).entrySet()) {
                        target.add(entry.getKey(), entry.getValue().deepCopy());
                    }
                }
                result.add(key, target);
            }
            return result;
        }
    }
}
