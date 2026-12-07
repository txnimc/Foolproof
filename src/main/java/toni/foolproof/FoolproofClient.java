package toni.foolproof;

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
import toni.foolproof.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link Foolproof#init}. Never runs on a dedicated server. */
public final class FoolproofClient {
    private static FoolproofPersistentData data;

    private FoolproofClient() {
    }

    public static void init() {
        data = FoolproofPersistentData.load();
        Foolproof.onServerStopping = () -> data.save();
        registerChecks();
        Foolproof.LOG.info("{} client ready", Foolproof.NAME);
    }

    public static boolean hasSeenWarning(String warning) {
        return data != null && data.seenWarnings.contains(warning);
    }

    public static void markSeen(String warning) {
        if (data != null && data.seenWarnings.add(warning)) data.save();
    }

    // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). They only run during a playtest.
    private static void registerChecks() {
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        PlaytestChecks.register("fp_crash_note", () -> {
            var report = new net.minecraft.CrashReport("Foolproof playtest", new Throwable("not a real crash"));
            //? if >=1.21 {
            String text = report.getFriendlyReport(net.minecraft.ReportType.CRASH);
            //?} else {
            /*String text = report.getFriendlyReport();
            *///?}
            int at = text.indexOf("// System note for AI");
            return PlaytestChecks.result(at > 0 && at < 80 && text.contains("Foolproof playtest"), "note at character " + at);
        });
        PlaytestChecks.register("fp_resourcepack_title", () -> {
            String title = I18n.get("pack.available.title");
            return PlaytestChecks.result("Optional Resourcepacks".equals(title), title);
        });
        PlaytestChecks.register("fp_connection_help", () -> {
            Component refused = ConnectionHelp.replacement(Component.translatable("disconnect.genericReason", "Connection refused: getsockopt"));
            Component other = ConnectionHelp.replacement(Component.translatable("disconnect.genericReason", "Timed out"));
            return PlaytestChecks.result(refused != null && refused.getString().contains("mcsrvstat") && other == null,
                refused == null ? "no help text" : "help text of " + refused.getString().length() + " characters");
        });
        PlaytestChecks.register("fp_server_ready", () -> PlaytestChecks.result(ServerReady.announced, "announced " + ServerReady.announced));
        // the reminder itself, sent the way a void death sends it
        PlaytestChecks.register("fp_void_reminder", () -> {
            var server = Minecraft.getInstance().getSingleplayerServer();
            if (server == null) return PlaytestChecks.result(false, "no integrated server");
            int before = VoidGraveReminder.sent;
            server.execute(() -> {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) VoidGraveReminder.remind(player);
            });
            return PlaytestChecks.result(true, "asked the server, sent before: " + before);
        });
        PlaytestChecks.register("fp_void_sent", () -> PlaytestChecks.result(VoidGraveReminder.sent > 0, VoidGraveReminder.sent + " sent"));
        PlaytestChecks.register("fp_quests_hint", () -> {
            boolean shown = QuestsHint.show();
            return PlaytestChecks.result(shown == Platform.get().isModLoaded("immersivemessages"), "shown " + shown);
        });
        // the world type prompt, without BCLib: open the Create World screen, then change the type like its button does
        PlaytestChecks.register("fp_worldtype_open", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            toni.foolproof.feature.WorldTypeGuard.forced = true;
            //? if >=26.1 {
            net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(minecraft, () -> minecraft.gui.setScreen(null));
            //?} else {
            /*net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(minecraft, null);
            *///?}
            return PlaytestChecks.result(true, "opening");
        });
        PlaytestChecks.register("fp_worldtype_change", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (!(minecraft.gui.screen() instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen screen))
                return PlaytestChecks.result(false, "the Create World screen is not open");
            var state = screen.getUiState();
            var before = state.getWorldType();
            var other = state.getNormalPresetList().stream().filter(entry -> !entry.equals(before)).findFirst().orElse(null);
            if (other == null) return PlaytestChecks.result(false, "only one world type");
            int asked = toni.foolproof.feature.WorldTypeGuard.asked;
            state.setWorldType(other);
            boolean prompt = minecraft.gui.screen() instanceof net.minecraft.client.gui.screens.ConfirmScreen;
            return PlaytestChecks.result(prompt && toni.foolproof.feature.WorldTypeGuard.asked == asked + 1 && state.getWorldType().equals(before),
                "prompt " + prompt + ", type kept " + state.getWorldType().equals(before));
        });
        PlaytestChecks.register("fp_seen", () -> {
            markSeen("playtest");
            return PlaytestChecks.result(hasSeenWarning("playtest") && FoolproofPersistentData.load().seenWarnings.contains("playtest"), "saved and read back");
        });
    }
}
