package toni.foolproof.mixin.ftb;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if >=1.19 {
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?} else {
/*import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
import toni.foolproof.feature.QuestsHint;

/** FTB Quests (optional, added by FoolproofMixinPlugin when installed): the player opened the quest screen. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "dev.ftb.mods.ftbquests.client.ClientQuestFile", remap = false)
public class QuestsOpenMixin {
    @Inject(method = "openQuestGui", at = @At("HEAD"), require = 0, remap = false)
    //? if >=1.19 {
    private void foolproof$opened(CallbackInfoReturnable<?> cir) {
    //?} else {
    /*private void foolproof$opened(CallbackInfo ci) {
    *///?}
        QuestsHint.onQuestsOpened();
    }
}
