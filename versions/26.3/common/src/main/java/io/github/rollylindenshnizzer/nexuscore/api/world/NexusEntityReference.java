package io.github.rollylindenshnizzer.nexuscore.api.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

public record NexusEntityReference(Identifier dimension, UUID entityId) {
    public static final Codec<NexusEntityReference> CODEC = RecordCodecBuilder.create(instance -> instance.group(Identifier.CODEC.fieldOf("Dimension").forGetter(NexusEntityReference::dimension), UUIDUtil.CODEC.fieldOf("Entity").forGetter(NexusEntityReference::entityId)).apply(instance, NexusEntityReference::new));

    public static NexusEntityReference empty() {
        return new NexusEntityReference(Identifier.fromNamespaceAndPath("minecraft", "overworld"), new UUID(0, 0));
    }

    public static NexusEntityReference of(Entity entity) {
        return new NexusEntityReference(entity.level().dimension().identifier(), entity.getUUID());
    }

    public Entity resolve(ServerLevel level) {
        if (!level.dimension().identifier().equals(dimension)) return null;
        return level.getEntity(entityId);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeIdentifier(dimension);
        buffer.writeUUID(entityId);
    }

    public static NexusEntityReference read(FriendlyByteBuf buffer) {
        return new NexusEntityReference(buffer.readIdentifier(), buffer.readUUID());
    }
}
