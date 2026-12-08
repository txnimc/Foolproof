package toni.foolproof.mixin.ftb;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.foolproof.feature.QuestsHint;

/** FTB Quests (optional, added by FoolproofMixinPlugin when installed): the player opened the quest screen. */
@Pseudo
@dev.kikugie.fletching_table.mixin.MixinIgnore // added by the mixin plugin, not by the generated list
@Mixin(targets = "dev.ftb.mods.ftbquests.client.ClientQuestFile", remap = false)
public class QuestsOpenMixin {
    @Inject(method = "openGui", at = @At("HEAD"), require = 0, remap = false)
    private static void foolproof$opened(CallbackInfoReturnable<?> cir) {
        QuestsHint.onQuestsOpened();
    }
}
