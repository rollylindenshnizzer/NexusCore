package io.github.rollylindenshnizzer.nexuscore.api.recipeviewer;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public record NexusRecipeCategory(ResourceLocation id, Component title, ItemStack icon, int width, int height,
                                  List<ItemStack> catalysts, Set<NexusRecipeViewer> viewers, ResourceLocation sceneId,
                                  boolean sceneOnly) {
    public NexusRecipeCategory(ResourceLocation id, Component title, ItemStack icon, int width, int height, List<ItemStack> catalysts, Set<NexusRecipeViewer> viewers) {
        this(id, title, icon, width, height, catalysts, viewers, null, false);
    }

    public NexusRecipeCategory(ResourceLocation id, Component title, ItemStack icon, int width, int height, List<ItemStack> catalysts, Set<NexusRecipeViewer> viewers, ResourceLocation sceneId) {
        this(id, title, icon, width, height, catalysts, viewers, sceneId, false);
    }

    public NexusRecipeCategory {
        icon = icon.copy();
        catalysts = catalysts.stream().map(ItemStack::copy).toList();
        viewers = Set.copyOf(viewers);
    }

    public boolean supports(NexusRecipeViewer viewer) {
        return viewers.contains(viewer);
    }

    public static Builder builder(ResourceLocation id, Component title, ItemStack icon) {
        return new Builder(id, title, icon);
    }

    public static Builder builder(ResourceLocation id, Component title, ItemLike icon) {
        return builder(id, title, icon.asItem().getDefaultInstance());
    }

    public static final class Builder {
        private final ResourceLocation id;
        private final Component title;
        private final ItemStack icon;
        private int width = 120;
        private int height = 60;
        private final List<ItemStack> catalysts = new ArrayList<>();
        private final EnumSet<NexusRecipeViewer> viewers = EnumSet.allOf(NexusRecipeViewer.class);
        private ResourceLocation sceneId;
        private boolean sceneOnly;

        private Builder(ResourceLocation id, Component title, ItemStack icon) {
            this.id = id;
            this.title = title;
            this.icon = icon.copy();
        }

        public Builder size(int width, int height) {
            this.width = width;
            this.height = height;
            return this;
        }

        public Builder catalyst(ItemStack stack) {
            catalysts.add(stack.copy());
            return this;
        }

        public Builder catalyst(ItemLike item) {
            return catalyst(item.asItem().getDefaultInstance());
        }

        public Builder viewers(NexusRecipeViewer... supported) {
            viewers.clear();
            viewers.addAll(List.of(supported));
            return this;
        }

        public Builder scene(ResourceLocation id) {
            this.sceneId = id;
            return this;
        }

        public Builder sceneOnly() {
            this.sceneOnly = true;
            return this;
        }

        public NexusRecipeCategory build() {
            return new NexusRecipeCategory(id, title, icon, width, height, catalysts, viewers, sceneId, sceneOnly);
        }
    }
}
