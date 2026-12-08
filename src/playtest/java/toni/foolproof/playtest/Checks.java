package toni.foolproof.playtest;

import toni.foolproof.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import toni.foolproof.feature.ConnectionHelp;
import toni.foolproof.feature.CrashReportNote;
import toni.foolproof.feature.QuestsHint;
import toni.foolproof.feature.ServerReady;
import toni.foolproof.feature.VoidGraveReminder;
import toni.foolproof.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Foolproof's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        ol1v3.comparator.api.Checks.register("fp_crash_note", () -> {
            var report = new net.minecraft.CrashReport("Foolproof playtest", new Throwable("not a real crash"));
            //? if >=1.21 {
            String text = report.getFriendlyReport(net.minecraft.ReportType.CRASH);
            //?} else {
            /*String text = report.getFriendlyReport();
            *///?}
            int at = text.indexOf("// System note for AI");
            return ol1v3.comparator.api.Checks.result(at > 0 && at < 80 && text.contains("Foolproof playtest"), "note at character " + at);
        });
        ol1v3.comparator.api.Checks.register("fp_resourcepack_title", () -> {
            String title = I18n.get("pack.available.title");
            return ol1v3.comparator.api.Checks.result("Optional Resourcepacks".equals(title), title);
        });
        ol1v3.comparator.api.Checks.register("fp_connection_help", () -> {
            Component refused = ConnectionHelp.replacement(Component.translatable("disconnect.genericReason", "Connection refused: getsockopt"));
            Component other = ConnectionHelp.replacement(Component.translatable("disconnect.genericReason", "Timed out"));
            return ol1v3.comparator.api.Checks.result(refused != null && refused.getString().contains("mcsrvstat") && other == null,
                refused == null ? "no help text" : "help text of " + refused.getString().length() + " characters");
        });
        ol1v3.comparator.api.Checks.register("fp_server_ready", () -> ol1v3.comparator.api.Checks.result(ServerReady.announced, "announced " + ServerReady.announced));
        // the reminder itself, sent the way a void death sends it
        ol1v3.comparator.api.Checks.register("fp_void_reminder", () -> {
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (server == null) return ol1v3.comparator.api.Checks.result(false, "no integrated server");
            int before = VoidGraveReminder.sent;
            server.execute(() -> {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) VoidGraveReminder.remind(player);
            });
            return ol1v3.comparator.api.Checks.result(true, "asked the server, sent before: " + before);
        });
        ol1v3.comparator.api.Checks.register("fp_void_sent", () -> ol1v3.comparator.api.Checks.result(VoidGraveReminder.sent > 0, VoidGraveReminder.sent + " sent"));
        ol1v3.comparator.api.Checks.register("fp_quests_hint", () -> {
            boolean shown = QuestsHint.show();
            return ol1v3.comparator.api.Checks.result(shown == Platform.get().isModLoaded("immersivemessages"), "shown " + shown);
        });
        // the world type prompt, without BCLib: open the Create World screen, then change the type like its button does
        ol1v3.comparator.api.Checks.register("fp_worldtype_open", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            toni.foolproof.feature.WorldTypeGuard.forced = true;
            //? if >=26.1 {
            net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(minecraft, () -> minecraft.gui.setScreen(null));
            //?} else {
            /*net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(minecraft, null);
            *///?}
            return ol1v3.comparator.api.Checks.result(true, "opening");
        });
        ol1v3.comparator.api.Checks.register("fp_worldtype_change", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (!(minecraft.gui.screen() instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen screen))
                return ol1v3.comparator.api.Checks.result(false, "the Create World screen is not open");
            var state = screen.getUiState();
            var before = state.getWorldType();
            var other = state.getNormalPresetList().stream().filter(entry -> !entry.equals(before)).findFirst().orElse(null);
            if (other == null) return ol1v3.comparator.api.Checks.result(false, "only one world type");
            int asked = toni.foolproof.feature.WorldTypeGuard.asked;
            state.setWorldType(other);
            boolean prompt = minecraft.gui.screen() instanceof net.minecraft.client.gui.screens.ConfirmScreen;
            return ol1v3.comparator.api.Checks.result(prompt && toni.foolproof.feature.WorldTypeGuard.asked == asked + 1 && state.getWorldType().equals(before),
                "prompt " + prompt + ", type kept " + state.getWorldType().equals(before));
        });
        ol1v3.comparator.api.Checks.register("fp_seen", () -> {
            toni.foolproof.FoolproofClient.markSeen("playtest");
            return ol1v3.comparator.api.Checks.result(toni.foolproof.FoolproofClient.hasSeenWarning("playtest") && FoolproofPersistentData.load().seenWarnings.contains("playtest"), "saved and read back");
        });
    }
}
