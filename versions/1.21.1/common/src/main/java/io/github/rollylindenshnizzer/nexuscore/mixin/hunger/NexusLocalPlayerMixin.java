package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(LocalPlayer.class)
public abstract class NexusLocalPlayerMixin {
    @ModifyConstant(method = "hasEnoughFoodToStartSprinting", constant = @Constant(floatValue = 6.0F, ordinal = 0), require = 0)
    private float nexuscore$sprintFoodThreshold(float original) {
        return NexusHungerApi.sprintHungerThreshold(original);
    }
}
