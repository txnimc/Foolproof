package toni.foolproof.playtest;

import toni.foolproof.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import toni.foolproof.feature.ConnectionHelp;
import toni.foolproof.feature.QuestsHint;
import toni.foolproof.feature.ServerReady;
import toni.foolproof.feature.VoidGraveReminder;
import toni.foolproof.feature.WorldTypeGuard;
import toni.foolproof.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Foolproof's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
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
        // with FTB Quests installed, client/quests.txt: joining the world queued the reminder, once
        ol1v3.comparator.api.Checks.register("fp_quests_joined", () -> ol1v3.comparator.api.Checks.result(
            Platform.get().isModLoaded("ftbquests") && QuestsHint.shown == 1 && !FoolproofClient.hasSeenWarning(QuestsHint.SEEN),
            "FTB Quests " + Platform.get().isModLoaded("ftbquests") + ", reminders " + QuestsHint.shown + ", seen " + FoolproofClient.hasSeenWarning(QuestsHint.SEEN)));
        // Immersive Messages draws it, and it is past its fade in (15 to 16 s) and before its fade out (25 s)
        ol1v3.comparator.api.Checks.register("fp_quests_showing", () -> {
            var message = message();
            if (message == null) return ol1v3.comparator.api.Checks.result(false, "no message");
            float seconds = message.animation.getCurrent();
            return ol1v3.comparator.api.Checks.result(seconds > 16.5F && seconds < 24.5F && message.getRawText().getString().contains("open Quests"),
                seconds + " s, " + message.getRawText().getString());
        });
        ol1v3.comparator.api.Checks.register("fp_quests_over", () -> ol1v3.comparator.api.Checks.result(message() == null, "message " + message()));
        ol1v3.comparator.api.Checks.register("fp_quests_quiet", () -> {
            int before = QuestsHint.shown;
            QuestsHint.onJoin();
            return ol1v3.comparator.api.Checks.result(FoolproofClient.hasSeenWarning(QuestsHint.SEEN) && QuestsHint.shown == before,
                "seen " + FoolproofClient.hasSeenWarning(QuestsHint.SEEN) + ", reminders " + before + " then " + QuestsHint.shown);
        });
        ol1v3.comparator.api.Checks.register("fp_quests_reset", () -> {
            try {
                var field = FoolproofClient.class.getDeclaredField("data");
                field.setAccessible(true);
                var data = (FoolproofPersistentData) field.get(null);
                data.seenWarnings.remove(QuestsHint.SEEN);
                data.save();
                return ol1v3.comparator.api.Checks.result(!FoolproofPersistentData.load().seenWarnings.contains(QuestsHint.SEEN), "forgotten");
            } catch (ReflectiveOperationException e) {
                return ol1v3.comparator.api.Checks.result(false, String.valueOf(e));
            }
        });
        // the world type prompt, without BCLib: open the Create World screen, then change the type like its button does
        ol1v3.comparator.api.Checks.register("fp_worldtype_open", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            WorldTypeGuard.forced = true;
            //? if >=1.19 {
            CreateWorldScreen.openFresh(minecraft, null);
            //?} else if >=1.17 {
            /*minecraft.setScreen(CreateWorldScreen.createFresh(null));
            *///?} else {
            /*minecraft.setScreen(CreateWorldScreen.create(null));
            *///?}
            return ol1v3.comparator.api.Checks.result(true, "opening");
        });
        // real clicks: to the options page (once), then on the World Type button
        ol1v3.comparator.api.Checks.register("fp_worldtype_change", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            int asked = WorldTypeGuard.asked;
            if (button("selectWorld.mapType") == null && !click("selectWorld.moreWorldOptions"))
                return ol1v3.comparator.api.Checks.result(false, "no options button");
            typeBefore = message("selectWorld.mapType");
            if (!click("selectWorld.mapType")) return ol1v3.comparator.api.Checks.result(false, "no World Type button");
            boolean prompt = minecraft.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen;
            return ol1v3.comparator.api.Checks.result(prompt && WorldTypeGuard.asked == asked + 1, "prompt " + prompt + ", was " + typeBefore);
        });
        // the prompt's answer, and what the World Type button says afterwards
        ol1v3.comparator.api.Checks.register("fp_worldtype_cancel", () -> answer("Cancel", false));
        ol1v3.comparator.api.Checks.register("fp_worldtype_yes", () -> answer("I'm sure!", true));
        // a real connection to a port nobody listens on; it leaves the world
        ol1v3.comparator.api.Checks.register("fp_connect_refused", () -> {
            Minecraft minecraft = Minecraft.getInstance();
            helpedBefore = ConnectionHelp.helped;
            // the public ways in leave the world first, which ends a playtest: only the screen and its connect()
            try {
                Class<?> type = net.minecraft.client.gui.screens.ConnectScreen.class;
                var parent = new net.minecraft.client.gui.screens.TitleScreen();
                //? if >=1.17 {
                var make = type.getDeclaredConstructor(net.minecraft.client.gui.screens.Screen.class);
                make.setAccessible(true);
                var screen = (net.minecraft.client.gui.screens.Screen) make.newInstance(parent);
                minecraft.setScreen(screen);
                var address = new net.minecraft.client.multiplayer.resolver.ServerAddress("127.0.0.1", 1);
                var connect = type.getDeclaredMethod("connect", Minecraft.class, net.minecraft.client.multiplayer.resolver.ServerAddress.class);
                connect.setAccessible(true);
                connect.invoke(screen, minecraft, address);
                //?} else {
                /*var unsafe = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                unsafe.setAccessible(true);
                Object screen = ((sun.misc.Unsafe) unsafe.get(null)).allocateInstance(type);
                for (var field : new String[] {"parent", "minecraft"}) {
                    var f = (field.equals("parent") ? type : net.minecraft.client.gui.screens.Screen.class).getDeclaredField(field);
                    f.setAccessible(true);
                    f.set(screen, field.equals("parent") ? parent : minecraft);
                }
                var connect = type.getDeclaredMethod("connect", String.class, int.class);
                connect.setAccessible(true);
                connect.invoke(screen, "127.0.0.1", 1);
                *///?}
            } catch (ReflectiveOperationException e) {
                return ol1v3.comparator.api.Checks.result(false, String.valueOf(e.getCause() == null ? e : e.getCause()));
            }
            return ol1v3.comparator.api.Checks.result(true, "connecting");
        });
        ol1v3.comparator.api.Checks.register("fp_connect_help", () -> ol1v3.comparator.api.Checks.result(
            ConnectionHelp.helped > helpedBefore && Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen,
            "helped " + ConnectionHelp.helped + ", screen " + Minecraft.getInstance().screen));
        // with a grave mod installed: remember the count, let the player die, then exactly one more was sent
        ol1v3.comparator.api.Checks.register("fp_death_before", () -> {
            sentBefore = VoidGraveReminder.sent;
            return ol1v3.comparator.api.Checks.result(VoidGraveReminder.graveModLoaded(), "grave mod " + VoidGraveReminder.graveModLoaded());
        });
        ol1v3.comparator.api.Checks.registerWithArgument("fp_death_sent", expected -> ol1v3.comparator.api.Checks.result(
            VoidGraveReminder.sent - sentBefore == Integer.parseInt(expected.trim()), (VoidGraveReminder.sent - sentBefore) + " sent"));
        ol1v3.comparator.api.Checks.register("fp_respawn", () -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
            return ol1v3.comparator.api.Checks.result(true, "respawned");
        });
        // with FTB Quests installed: open its screen like its key does
        ol1v3.comparator.api.Checks.register("fp_ftb_open", () -> {
            try {
                Class<?> type = Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile");
                Object file = type.getField("INSTANCE").get(null);
                var open = type.getDeclaredMethod("openQuestGui");
                open.setAccessible(true);
                open.invoke(file);
                return ol1v3.comparator.api.Checks.result(true, "opened");
            } catch (ReflectiveOperationException e) {
                return ol1v3.comparator.api.Checks.result(false, String.valueOf(e.getCause() == null ? e : e.getCause()));
            }
        });
        ol1v3.comparator.api.Checks.register("fp_ftb_changed", () -> ol1v3.comparator.api.Checks.result(
            toni.foolproof.feature.FtbButtons.removed > 0 && FoolproofClient.hasSeenWarning(QuestsHint.SEEN),
            "buttons removed " + toni.foolproof.feature.FtbButtons.removed + ", seen " + FoolproofClient.hasSeenWarning(QuestsHint.SEEN)));
        ol1v3.comparator.api.Checks.register("fp_seen", () -> {
            toni.foolproof.FoolproofClient.markSeen("playtest");
            return ol1v3.comparator.api.Checks.result(toni.foolproof.FoolproofClient.hasSeenWarning("playtest") && FoolproofPersistentData.load().seenWarnings.contains("playtest"), "saved and read back");
        });
    }

    /** What Immersive Messages has on screen (or is waiting to fade in), null for nothing. */
    private static toni.immersivemessages.api.ImmersiveMessage message() {
        try {
            var field = toni.immersivemessages.ImmersiveMessagesManager.class.getDeclaredField("currentTooltip");
            field.setAccessible(true);
            return (toni.immersivemessages.api.ImmersiveMessage) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String typeBefore;
    private static int helpedBefore;
    private static int sentBefore;

    private static AbstractWidget button(String key) {
        String label = I18n.get(key);
        for (var child : Minecraft.getInstance().screen.children())
            if (child instanceof AbstractWidget widget && widget.visible && widget.getMessage().getString().startsWith(label)) return widget;
        return null;
    }

    private static String message(String key) {
        AbstractWidget widget = button(key);
        return widget == null ? null : widget.getMessage().getString();
    }

    private static boolean click(String key) {
        AbstractWidget widget = button(key);
        return widget != null && Minecraft.getInstance().screen.mouseClicked(widget.x + widget.getWidth() / 2.0, widget.y + 10, 0);
    }

    private static ol1v3.comparator.api.Checks.Result answer(String button, boolean changes) {
        if (!click(button)) return ol1v3.comparator.api.Checks.result(false, "no button " + button);
        String now = message("selectWorld.mapType");
        return ol1v3.comparator.api.Checks.result(now != null && now.equals(typeBefore) != changes, "before " + typeBefore + ", now " + now);
    }
}
