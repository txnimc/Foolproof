package toni.foolproof.mixin;

import net.minecraft.CrashReport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import toni.foolproof.feature.CrashReportNote;

@Mixin(CrashReport.class)
public class CrashReportMixin {
    //? if >=1.21 {
    @Inject(method = "getFriendlyReport(Lnet/minecraft/ReportType;Ljava/util/List;)Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    //?} else {
    /*@Inject(method = "getFriendlyReport()Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    *///?}
    private void foolproof$addNote(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(CrashReportNote.addTo(cir.getReturnValue()));
    }
}
