package toni.foolproof.feature;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
//? if >=1.19 {
import net.minecraft.network.chat.contents.TranslatableContents;
//?} else {
/*import net.minecraft.network.chat.TranslatableComponent;
*///?}

/** A "Connection refused" disconnect reason gets an explanation of what to check (mixin/client/DisconnectedScreenMixin). */
public final class ConnectionHelp {
    /** How many screens were given the help (for the playtests). */
    public static int helped;

    private ConnectionHelp() {
    }

    private static boolean isRefused(String message) {
        // Java 8, which 1.16.5 runs on, words the same error differently
        return message.contains("Connection refused: getsockopt")
            /*? if <1.17 {*//*|| message.contains("Connection refused: no further information")*//*?}*/;
    }

    /** The reason to show instead, or null to leave it alone. */
    public static Component replacement(Component reason) {
        try {
            //? if >=1.19 {
            if (reason == null || !(reason.getContents() instanceof TranslatableContents contents)) return null;
            //?} else {
            /*if (!(reason instanceof TranslatableComponent contents)) return null;
            *///?}
            Object[] args = contents.getArgs();
            if (args.length == 0 || !isRefused(String.valueOf(args[0]))) return null;
            return Component.empty()
                .append(reason)
                .append("\n\nThis usually means the server is down, or the network is blocking it!\n")
                .append("\n▪ Check if your server is visible to others with ")
                .append(Component.literal("https://mcsrvstat.us/").withStyle(ChatFormatting.AQUA, ChatFormatting.UNDERLINE))
                .append("\n▪ If it's not reachable, make sure the port is open!")
                .append("\n▪ If it is up, check your internet connection and firewall settings!");
        } catch (RuntimeException e) {
            return null;
        }
    }
}
