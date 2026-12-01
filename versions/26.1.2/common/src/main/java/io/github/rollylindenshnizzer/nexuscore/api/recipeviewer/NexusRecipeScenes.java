package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class NexusRecipeScenes {
    private static final Map<Identifier, SceneRenderer> RENDERERS = new ConcurrentHashMap<>();

    private NexusRecipeScenes() {
    }

    public static void register(Identifier id, SceneRenderer renderer) {
        if (RENDERERS.putIfAbsent(id, renderer) != null) {
            throw new IllegalArgumentException("Duplicate recipe scene " + id);
        }
    }

    public static void render(NexusRecipeCategory category, NexusRecipeDisplay recipe, GuiGraphicsExtractor graphics, int x, int y) {
        render(category, recipe, graphics, x, y, -1, -1);
    }

    public static void render(NexusRecipeCategory category, NexusRecipeDisplay recipe, GuiGraphicsExtractor graphics, int x, int y, double mouseX, double mouseY) {
        if (category.sceneId() == null) {
            return;
        }
        SceneRenderer renderer = RENDERERS.get(category.sceneId());
        if (renderer instanceof InteractiveSceneRenderer interactive) {
            interactive.render(graphics, recipe, x, y, category.width(), category.height(), mouseX, mouseY);
        } else if (renderer != null) {
            renderer.render(graphics, recipe, x, y, category.width(), category.height());
        }
    }

    @FunctionalInterface
    public interface SceneRenderer {
        void render(GuiGraphicsExtractor graphics, NexusRecipeDisplay recipe, int x, int y, int width, int height);
    }

    @FunctionalInterface
    public interface InteractiveSceneRenderer extends SceneRenderer {
        void render(GuiGraphicsExtractor graphics, NexusRecipeDisplay recipe, int x, int y, int width, int height, double mouseX, double mouseY);

        @Override
        default void render(GuiGraphicsExtractor graphics, NexusRecipeDisplay recipe, int x, int y, int width, int height) {
            render(graphics, recipe, x, y, width, height, -1, -1);
        }
    }
}
