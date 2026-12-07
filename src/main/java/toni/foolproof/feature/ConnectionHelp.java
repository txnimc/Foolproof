package toni.foolproof.feature;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** A "Connection refused" disconnect reason gets an explanation of what to check (mixin/client/DisconnectedScreenMixin). */
public final class ConnectionHelp {
    private ConnectionHelp() {
    }

    /** The reason to show instead, or null to leave it alone. */
    public static Component replacement(Component reason) {
        try {
            if (reason == null || !(reason.getContents() instanceof TranslatableContents contents)) return null;
            Object[] args = contents.getArgs();
            if (args.length == 0 || !String.valueOf(args[0]).contains("Connection refused: getsockopt")) return null;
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
