package toni.foolproof.mixin.ftb;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import toni.foolproof.feature.FtbButtons;

/** FTB Quests (optional): after the quest screen's bottom button panel added its buttons, the auto-pin one goes. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "dev.ftb.mods.ftbquests.gui.quests.OtherButtonsPanelBottom", remap = false)
public class OtherButtonsPanelBottomMixin {
    @Inject(method = "addWidgets", at = @At("TAIL"), require = 0, remap = false)
    private void foolproof$removeAutoPin(CallbackInfo ci) {
        FtbButtons.removeAutoPin(this);
    }
}
