package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

@Mixin(Consumable.class)
public abstract class NexusConsumableMixin {
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void nexuscore$beforeConsume(Level level, LivingEntity user, ItemStack stack, CallbackInfoReturnable<ItemStack> cir, @Share("foodStack") LocalRef<ItemStack> saved) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food != null) {
            saved.set(stack.copy());
            if (user instanceof Player player) {
                NexusHungerApi.beforePlayerEats(player, level, stack, food);
            }
        }
    }

    @Inject(method = "onConsume", at = @At("RETURN"))
    private void nexuscore$afterConsume(Level level, LivingEntity user, ItemStack stack, CallbackInfoReturnable<ItemStack> cir, @Share("foodStack") LocalRef<ItemStack> saved) {
        ItemStack original = saved.get();
        if (original == null) {
            return;
        }
        FoodProperties food = original.get(DataComponents.FOOD);
        if (food == null) {
            return;
        }
        NexusHungerApi.afterLivingEntityEats(user, level, original, food);
        if (user instanceof Player player) {
            NexusHungerApi.afterPlayerEats(player, level, original, food);
        }
    }
}
