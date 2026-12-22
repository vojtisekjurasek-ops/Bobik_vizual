package dev.visual.mixin;

import dev.visual.DonutVisual;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void donutvisual$zoom(CallbackInfoReturnable<Float> cir) {
        if (DonutVisual.zooming()) cir.setReturnValue(cir.getReturnValueF() / 4.0f);
    }
}
