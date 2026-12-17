package dev.bwalert.mixin;

import dev.bwalert.Tracker;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public class TickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void bwalert$tick(CallbackInfo ci) {
        Tracker.tick((MinecraftClient) (Object) this);
    }
}
