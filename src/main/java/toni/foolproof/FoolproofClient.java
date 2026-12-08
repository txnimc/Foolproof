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
    }
}
