package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class NexusLivingEntityMixin {
    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("TAIL"))
    private void nexuscore$afterEntityEats(Level level, ItemStack stack, FoodProperties properties, CallbackInfoReturnable<ItemStack> cir) {
        NexusHungerApi.afterLivingEntityEats((LivingEntity) (Object) this, level, stack, properties);
    }
}
