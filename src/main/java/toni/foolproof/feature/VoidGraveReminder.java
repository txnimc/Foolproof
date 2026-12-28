package toni.foolproof.feature;

import java.util.Set;
import net.minecraft.network.chat.Component;
//? if >=1.19 {
import net.minecraft.network.chat.ChatMessageContent;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.MessageSigner;
import net.minecraft.network.chat.OutgoingPlayerChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
//?} else {
/*import net.minecraft.ChatFormatting;
import net.minecraft.Util;
*///?}
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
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
        // /kill is the same damage source on these versions, so the height decides
        //? if >=1.17 {
        int bottom = player.level.getMinBuildHeight();
        //?} else {
        /*int bottom = 0;
        *///?}
        if (source != DamageSource.OUT_OF_WORLD || player.getY() >= bottom || !graveModLoaded()) return;
        remind(player);
    }

    /** Shown like a whisper from "The Void". */
    public static void remind(ServerPlayer player) {
        String text = "Your grave is still accessible at Y=0!";
        //? if >=1.19 {
        PlayerChatMessage message = PlayerChatMessage.unsigned(MessageSigner.create(player.getUUID()), new ChatMessageContent(text));
        var source = player.createCommandSourceStack();
        source.sendChatMessage(OutgoingPlayerChatMessage.create(message), false,
            ChatType.bind(ChatType.MSG_COMMAND_INCOMING, source.getServer().registryAccess(), Component.literal("The Void")));
        //?} else {
        /*player.sendMessage(Component.translatable("commands.message.display.incoming", Component.literal("The Void"), Component.literal(text))
            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC), Util.NIL_UUID);
        *///?}
        sent++;
    }
}
