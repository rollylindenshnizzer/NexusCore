package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.ArrayDeque;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class NexusPlayerMixin {
    @Unique
    private final ArrayDeque<ItemStack> nexuscore$playerFoodSnapshots = new ArrayDeque<>();

    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void nexuscore$addPlayerAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        NexusHungerApi.addPlayerAttributes(cir.getReturnValue());
    }

    @Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
    private void nexuscore$modifyStarvationProtection(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && NexusHungerApi.ignoreStarvationDamage((Player) (Object) this, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "canEat", at = @At("RETURN"), cancellable = true)
    private void nexuscore$allowFullHungerEating(boolean canAlwaysEat, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && NexusHungerApi.allowEatingAtFullHunger((Player) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("HEAD"))
    private void nexuscore$beforePlayerEats(Level level, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        nexuscore$playerFoodSnapshots.push(stack.copy());
        NexusHungerApi.beforePlayerEats((Player) (Object) this, level, stack, stack.getItem().getFoodProperties());
    }

    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void nexuscore$afterPlayerEats(Level level, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack consumed = nexuscore$playerFoodSnapshots.pop();
        NexusHungerApi.afterPlayerEats((Player) (Object) this, level, consumed, consumed.getItem().getFoodProperties());
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nexuscore$tickPlayer(CallbackInfo ci) {
        NexusHungerApi.tickPlayer((Player) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nexuscore$savePlayer(CompoundTag tag, CallbackInfo ci) {
        NexusHungerApi.savePlayer((Player) (Object) this, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nexuscore$loadPlayer(CompoundTag tag, CallbackInfo ci) {
        NexusHungerApi.loadPlayer((Player) (Object) this, tag);
    }
}
