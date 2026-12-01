package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class NexusMinecraftServerMixin {
    @Inject(method = "runServer", at = @At("HEAD"))
    private void nexuscore$serverStarting(CallbackInfo ci) {
        NexusHungerApi.serverStarting((MinecraftServer) (Object) this);
    }
}
