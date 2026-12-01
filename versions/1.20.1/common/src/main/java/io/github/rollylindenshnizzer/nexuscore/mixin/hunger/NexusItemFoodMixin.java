package io.github.rollylindenshnizzer.nexuscore.mixin.hunger;

import io.github.rollylindenshnizzer.nexuscore.api.hunger.NexusHungerValues;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class NexusItemFoodMixin {
    @Inject(method = "getFoodProperties", at = @At("RETURN"), cancellable = true)
    private void nexuscore$foodProperties(CallbackInfoReturnable<FoodProperties> cir) {
        if (cir.getReturnValue() != null) {
            cir.setReturnValue(NexusHungerValues.apply((Item) (Object) this, cir.getReturnValue()));
        }
    }
}
