package io.github.rollylindenshnizzer.nexuscore.fabric.mixin.world;

import io.github.rollylindenshnizzer.nexuscore.api.world.NexusTemporaryPlatformBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class NexusTemporaryPlatformPlacementMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void nexuscore$preventTemporaryPlatformPlacement(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof NexusTemporaryPlatformBlock) {
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
