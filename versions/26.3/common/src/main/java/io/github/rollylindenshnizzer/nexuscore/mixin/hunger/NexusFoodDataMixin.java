package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerApi;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public abstract class NexusFoodDataMixin {
    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @ModifyVariable(method = "setFoodLevel", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int nexuscore$capFoodLevel(int value) {
        int maximum = NexusHungerApi.maximumHunger();
        return maximum == Integer.MAX_VALUE ? value : Mth.clamp(value, 0, maximum);
    }

    @ModifyVariable(method = "setSaturation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float nexuscore$capSaturation(float value) {
        int maximum = NexusHungerApi.maximumHunger();
        return maximum == Integer.MAX_VALUE ? value : Mth.clamp(value, 0.0F, Math.min(foodLevel, maximum));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nexuscore$capLoadedFoodData(ValueInput tag, CallbackInfo ci) {
        int maximum = NexusHungerApi.maximumHunger();
        if (maximum != Integer.MAX_VALUE) {
            foodLevel = Mth.clamp(foodLevel, 0, maximum);
            saturationLevel = Mth.clamp(saturationLevel, 0.0F, foodLevel);
        }
    }

    @ModifyConstant(method = "tick", constant = @Constant(intValue = 20, ordinal = 0), require = 0)
    private int nexuscore$disableSaturationRegen(int original) {
        return NexusHungerApi.disableSaturationRegeneration() ? 21 : original;
    }

    @ModifyConstant(method = "tick", constant = @Constant(intValue = 18, ordinal = 0), require = 0)
    private int nexuscore$regenThreshold(int original) {
        return NexusHungerApi.passiveRegenerationHungerThreshold(original);
    }

    @ModifyConstant(method = "tick", constant = @Constant(intValue = 80, ordinal = 0), require = 0)
    private int nexuscore$regenInterval(int original, ServerPlayer player) {
        return NexusHungerApi.passiveRegenerationInterval(player, foodLevel, original);
    }
}
