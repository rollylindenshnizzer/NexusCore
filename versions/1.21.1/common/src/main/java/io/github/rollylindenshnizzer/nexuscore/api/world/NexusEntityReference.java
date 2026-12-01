package io.github.rollylindenshnizzer.nexuscore.api.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

public record NexusEntityReference(ResourceLocation dimension, UUID entityId) {
    public static final Codec<NexusEntityReference> CODEC = RecordCodecBuilder.create(instance -> instance.group(ResourceLocation.CODEC.fieldOf("Dimension").forGetter(NexusEntityReference::dimension), UUIDUtil.CODEC.fieldOf("Entity").forGetter(NexusEntityReference::entityId)).apply(instance, NexusEntityReference::new));

    public static NexusEntityReference empty() {
        return new NexusEntityReference(ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"), new UUID(0, 0));
    }

    public static NexusEntityReference of(Entity entity) {
        return new NexusEntityReference(entity.level().dimension().location(), entity.getUUID());
    }

    public Entity resolve(ServerLevel level) {
        if (!level.dimension().location().equals(dimension)) return null;
        return level.getEntity(entityId);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(dimension);
        buffer.writeUUID(entityId);
    }

    public static NexusEntityReference read(FriendlyByteBuf buffer) {
        return new NexusEntityReference(buffer.readResourceLocation(), buffer.readUUID());
    }
}
