package io.github.rollylindenshnizzer.nexuscore.client.config;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class NexusConfigScreens {
    private static final Map<String, Entry> SCREENS = new LinkedHashMap<>();

    private NexusConfigScreens() {
    }

    public static synchronized void register(String modId, Component title, Function<Screen, Screen> factory) {
        SCREENS.put(modId, new Entry(title, factory));
    }

    public static synchronized Entry get(String modId) {
        return SCREENS.get(modId);
    }

    public record Entry(Component title, Function<Screen, Screen> factory) {
    }
}
