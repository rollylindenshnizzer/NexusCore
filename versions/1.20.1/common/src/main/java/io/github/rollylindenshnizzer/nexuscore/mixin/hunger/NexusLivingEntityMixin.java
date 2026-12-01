package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.ArrayDeque;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class NexusLivingEntityMixin {
    @Unique
    private final ArrayDeque<ItemStack> nexuscore$livingentityFoodSnapshots = new ArrayDeque<>();

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void nexuscore$captureEntityFood(Level level, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        nexuscore$livingentityFoodSnapshots.push(stack.copy());
    }

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void nexuscore$afterEntityEats(Level level, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack consumed = nexuscore$livingentityFoodSnapshots.pop();
        NexusHungerApi.afterLivingEntityEats((LivingEntity) (Object) this, level, consumed, consumed.getItem().getFoodProperties());
    }
}
