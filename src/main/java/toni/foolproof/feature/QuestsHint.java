package toni.foolproof.feature;

import net.minecraft.client.Minecraft;
import toni.foolproof.Foolproof;
import toni.foolproof.FoolproofClient;
import toni.foolproof.platform.Platform;

/**
 * With FTB Quests installed, a player who has never opened the quest book is reminded of it when joining a world.
 * The reminder is an Immersive Messages message: without that mod (optional) there is none. Client only.
 */
public final class QuestsHint {
    public static final String SEEN = "quests";
    public static int shown;

    private QuestsHint() {
    }

    public static void onJoin() {
        if (!Platform.get().isModLoaded("ftbquests") || FoolproofClient.hasSeenWarning(SEEN)) return;
        show();
    }

    public static boolean show() {
        //? if >=1.20 {
        /*if (!Platform.get().isModLoaded("immersivemessages") || Minecraft.getInstance().player == null) return false;
        try {
            toni.foolproof.compat.ImmersiveHint.show("You can open Quests from the book in the top-left of your inventory!");
            shown++;
            return true;
        } catch (RuntimeException | LinkageError e) {
            Foolproof.LOG.warn("Could not show the quest book reminder", e);
            return false;
        }
        *///?} else {
        return false;
        //?}
    }

    /** FTB Quests opened its screen (mixin/ftb/QuestsOpenMixin): never remind again. */
    public static void onQuestsOpened() {
        FoolproofClient.markSeen(SEEN);
    }
}
