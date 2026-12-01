package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class NexusPlayerMixin {
    @Inject(method = "createAttributes", at = @At("RETURN"))
    private static void nexuscore$addPlayerAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        NexusHungerApi.addPlayerAttributes(cir.getReturnValue());
    }

    @Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
    private void nexuscore$modifyStarvationProtection(ServerLevel level, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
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

    @Inject(method = "tick", at = @At("TAIL"))
    private void nexuscore$tickPlayer(CallbackInfo ci) {
        NexusHungerApi.tickPlayer((Player) (Object) this);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nexuscore$savePlayer(ValueOutput tag, CallbackInfo ci) {
        NexusHungerApi.savePlayer((Player) (Object) this, tag);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nexuscore$loadPlayer(ValueInput tag, CallbackInfo ci) {
        NexusHungerApi.loadPlayer((Player) (Object) this, tag);
    }
}
