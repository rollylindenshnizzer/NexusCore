package io.github.rollylindenshnizzer.nexuscore.mixin.damage;

import io.github.rollylindenshnizzer.nexuscore.api.damage.NexusPeriodicBurnDamage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class NexusPeriodicBurnMixin {
    @ModifyArg(method = "baseTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z", ordinal = 0), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSources;onFire()Lnet/minecraft/world/damagesource/DamageSource;")), index = 2, require = 1)
    private float nexuscore$periodicBurn(ServerLevel level, DamageSource source, float amount) {
        return NexusPeriodicBurnDamage.adjust((Entity) (Object) this, source, amount);
    }

    @Inject(method = "setRemainingFireTicks", at = @At("HEAD"), require = 1)
    private void nexuscore$fireTicksChanged(int ticks, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;
        NexusPeriodicBurnDamage.fireTicksChanged(entity, entity.getRemainingFireTicks(), ticks);
    }
}
