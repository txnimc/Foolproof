package toni.foolproof.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.foolproof.Foolproof;
import toni.foolproof.feature.ServerReady;

/** Server started (its first tick) and stopping, on every loader. */
@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @Unique private boolean foolproof$started;

    @Inject(method = "tickServer", at = @At("HEAD"))
    private void foolproof$firstTick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        if (foolproof$started) return;
        foolproof$started = true;
        ServerReady.onServerStarted();
    }

    @Inject(method = "stopServer", at = @At("HEAD"))
    private void foolproof$stopping(CallbackInfo ci) {
        Foolproof.onServerStopping();
    }
}
