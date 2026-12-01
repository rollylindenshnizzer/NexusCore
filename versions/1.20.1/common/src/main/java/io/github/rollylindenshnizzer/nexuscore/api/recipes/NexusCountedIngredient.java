package io.github.rollylindenshnizzer.nexuscore.api.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.Ingredient;

public record NexusCountedIngredient(Ingredient ingredient, int count) {
    private static final Codec<Ingredient> INGREDIENT_CODEC = Codec.PASSTHROUGH.comapFlatMap(dynamic -> {
        try {
            Ingredient ingredient = Ingredient.fromJson(dynamic.convert(JsonOps.INSTANCE).getValue());
            return ingredient.isEmpty() ? DataResult.error(() -> "Empty ingredient") : DataResult.success(ingredient);
        } catch (RuntimeException exception) {
            return DataResult.error(() -> exception.getMessage());
        }
    }, ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));

    public static final Codec<NexusCountedIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(INGREDIENT_CODEC.fieldOf("ingredient").forGetter(NexusCountedIngredient::ingredient), Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(NexusCountedIngredient::count)).apply(instance, NexusCountedIngredient::new));

    public static final PacketCodec STREAM_CODEC = new PacketCodec();

    public static final class PacketCodec {
        public NexusCountedIngredient decode(FriendlyByteBuf buffer) {
            return new NexusCountedIngredient(Ingredient.fromNetwork(buffer), buffer.readVarInt());
        }

        public void encode(FriendlyByteBuf buffer, NexusCountedIngredient entry) {
            entry.ingredient().toNetwork(buffer);
            buffer.writeVarInt(entry.count());
        }
    }

    public NexusCountedIngredient {
        if (ingredient == null || count < 1 || count > 64) {
            throw new IllegalArgumentException("Ingredient and count must be valid");
        }
    }
}
