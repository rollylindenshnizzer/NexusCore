package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectInstance.class)
public abstract class NexusMobEffectInstanceClientMixin {
    @Inject(method = "endsWithin", at = @At("RETURN"), cancellable = true)
    private void nexuscore$stabilizeEffectIcons(int ticks, CallbackInfoReturnable<Boolean> cir) {
        if (ticks != 200 || !cir.getReturnValue()) {
            return;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && NexusHungerApi.suppressShortEffectFade((MobEffectInstance) (Object) this, player.getFoodData().getFoodLevel(), ticks)) {
            cir.setReturnValue(false);
        }
    }
}
