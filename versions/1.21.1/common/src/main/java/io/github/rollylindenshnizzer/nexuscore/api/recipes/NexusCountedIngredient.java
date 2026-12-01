package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;

public record NexusCountedIngredient(Ingredient ingredient, int count) {
    public static final Codec<NexusCountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(NexusCountedIngredient::ingredient), Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(NexusCountedIngredient::count)).apply(instance, NexusCountedIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, NexusCountedIngredient> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public NexusCountedIngredient decode(RegistryFriendlyByteBuf buffer) {
            return new NexusCountedIngredient(Ingredient.CONTENTS_STREAM_CODEC.decode(buffer), buffer.readVarInt());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buffer, NexusCountedIngredient entry) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, entry.ingredient());
            buffer.writeVarInt(entry.count());
        }
    };

    public NexusCountedIngredient {
        if (ingredient == null || count < 1 || count > 64) {
            throw new IllegalArgumentException("Ingredient and count must be valid");
        }
    }
}
