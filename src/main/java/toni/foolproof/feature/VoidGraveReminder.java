package toni.foolproof.feature;

import java.util.Set;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import toni.foolproof.platform.Platform;

/** With a grave mod installed, a player who dies in the void is told the grave still exists (mixin/ServerPlayerMixin). */
public final class VoidGraveReminder {
    private static final Set<String> GRAVE_MODS = Set.of("yigd", "corpse", "universal_graves");
    /** How many reminders were sent (for the playtests). */
    public static volatile int sent;

    private VoidGraveReminder() {
    }

    public static boolean graveModLoaded() {
        return GRAVE_MODS.stream().anyMatch(Platform.get()::isModLoaded);
    }

    public static void onDeath(ServerPlayer player, DamageSource source) {
        if (!source.is(DamageTypes.FELL_OUT_OF_WORLD) || !graveModLoaded()) return;
        remind(player);
    }

    /** Shown like a whisper from "The Void". */
    public static void remind(ServerPlayer player) {
        PlayerChatMessage message = PlayerChatMessage.unsigned(player.getUUID(), "Your grave is still accessible at Y=0!");
        var source = player.createCommandSourceStack();
        source.sendChatMessage(new OutgoingChatMessage.Player(message), false,
            ChatType.bind(ChatType.MSG_COMMAND_INCOMING, source.getServer().registryAccess(), Component.literal("The Void")));
        sent++;
    }
}
