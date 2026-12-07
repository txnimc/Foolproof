package toni.foolproof.mixin.client;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.foolproof.feature.WorldTypeGuard;

@Mixin(WorldCreationUiState.class)
public class WorldCreationUiStateMixin {
    @Inject(method = "setWorldType", at = @At("HEAD"), cancellable = true)
    private void foolproof$askFirst(WorldCreationUiState.WorldTypeEntry worldType, CallbackInfo ci) {
        if (WorldTypeGuard.intercept((WorldCreationUiState) (Object) this, worldType)) ci.cancel();
    }
}
