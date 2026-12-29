package knife.mixin;

import knife.Effects;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class TickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void visuals$tick(CallbackInfo ci) { Effects.tick((Minecraft) (Object) this); }
}
