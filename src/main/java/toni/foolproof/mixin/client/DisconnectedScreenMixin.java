package toni.foolproof.mixin.client;

import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.foolproof.feature.ConnectionHelp;

/** Before the screen lays out its text: swap the reason for the one with help, when there is one. */
@Mixin(DisconnectedScreen.class)
public class DisconnectedScreenMixin {
    //? if >=1.21 {
    @Shadow @Final @Mutable private net.minecraft.network.DisconnectionDetails details;

    @Inject(method = "init", at = @At("HEAD"))
    private void foolproof$help(CallbackInfo ci) {
        Component better = ConnectionHelp.replacement(details.reason());
        if (better != null) details = new net.minecraft.network.DisconnectionDetails(better, details.report(), details.bugReportLink());
    }
    //?} else {
    /*@Shadow @Final @Mutable private Component reason;

    @Inject(method = "init", at = @At("HEAD"))
    private void foolproof$help(CallbackInfo ci) {
        Component better = ConnectionHelp.replacement(reason);
        if (better != null) reason = better;
    }
    *///?}
}
