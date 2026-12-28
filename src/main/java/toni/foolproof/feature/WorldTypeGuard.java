package toni.foolproof.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import toni.foolproof.platform.Platform;

/**
 * With BetterEnd / BetterNether (BCLib) installed, changing the world type on the Create World screen asks first:
 * picking another type than "BetterX" breaks their world generation. Client only (mixin/client/WorldGenSettingsComponentMixin).
 */
public final class WorldTypeGuard {
    /** For the playtests: ask even without BCLib. */
    public static boolean forced;
    public static int asked;

    private WorldTypeGuard() {
    }

    /** true when the change must wait for the player's answer: it then runs once they say yes. */
    public static boolean intercept(Runnable change) {
        if (!(forced || Platform.get().isModLoaded("bclib"))) return false;
        Minecraft minecraft = Minecraft.getInstance();
        Screen screen = minecraft.gui.screen();
        if (!(screen instanceof CreateWorldScreen)) return false;
        asked++;
        minecraft.gui.setScreen(new ConfirmScreen(
            yes -> {
                if (yes) change.run();
                // back to the Create World screen, which rebuilds its buttons from its settings
                minecraft.gui.setScreen(screen);
            },
            Component.literal("Changing World Type May Break World Generation!"),
            Component.literal("You have BetterEnd or BetterNether installed, changing the world type is not recommended! Are you sure you want to change it?"),
            Component.literal("I'm sure!"),
            Component.literal("Cancel")));
        return true;
    }
}
