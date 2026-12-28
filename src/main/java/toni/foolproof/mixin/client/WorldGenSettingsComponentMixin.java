package toni.foolproof.mixin.client;

import java.util.Optional;
import net.minecraft.client.gui.screens.worldselection.WorldGenSettingsComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import toni.foolproof.feature.WorldTypeGuard;
//? if >=1.17 {
import net.minecraft.client.gui.components.CycleButton;
import org.spongepowered.asm.mixin.injection.ModifyArg;
//?} else {
/*import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/** The World Type button on the Create World screen's options page. */
@Mixin(WorldGenSettingsComponent.class)
public class WorldGenSettingsComponentMixin {
    @Shadow private Optional<?> preset;

    //? if >=1.17 {
    // the second of the three cycle buttons made there; the button has already changed when this runs
    @ModifyArg(method = "init", index = 5, at = @At(value = "INVOKE", ordinal = 1,
        target = "Lnet/minecraft/client/gui/components/CycleButton$Builder;create(IIIILnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/CycleButton$OnValueChange;)Lnet/minecraft/client/gui/components/CycleButton;"))
    private CycleButton.OnValueChange<Object> foolproof$askFirst(CycleButton.OnValueChange<Object> original) {
        return (button, wanted) -> {
            Object current = preset.orElse(null);
            if (wanted.equals(current) || !WorldTypeGuard.intercept(() -> original.onValueChange(button, wanted))) original.onValueChange(button, wanted);
            else if (current != null) button.setValue(current);
        };
    }
    //?} else {
    /*@Shadow private Button typeButton;

    @Inject(method = "init", at = @At("TAIL"))
    private void foolproof$askFirst(CallbackInfo ci) {
        ButtonAccessor button = (ButtonAccessor) typeButton;
        Button.OnPress original = button.foolproof$getOnPress();
        button.foolproof$setOnPress(pressed -> {
            if (!preset.isPresent() || !WorldTypeGuard.intercept(() -> original.onPress(pressed))) original.onPress(pressed);
        });
    }
    *///?}
}
