package toni.foolproof.mixin;

import com.mojang.brigadier.exceptions.BuiltInExceptionProvider;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** "Unknown command" also is what a player without permission gets for a command that exists: say so. */
@Mixin(Commands.class)
public class CommandsMixin {
    @Redirect(method = "getParseException", at = @At(value = "INVOKE", remap = false,
        target = "Lcom/mojang/brigadier/exceptions/BuiltInExceptionProvider;dispatcherUnknownCommand()Lcom/mojang/brigadier/exceptions/SimpleCommandExceptionType;"))
    private static SimpleCommandExceptionType foolproof$unknownCommand(BuiltInExceptionProvider instance) {
        return new SimpleCommandExceptionType(Component.literal("Unknown command! You may not have permission to use commands"));
    }

    // 1.20.1 does not go through getParseException for ordinary commands: Brigadier throws while executing, and
    // performCommand prints the exception's message.
    //? if <1.21 {
    /*@Redirect(method = "performCommand", at = @At(value = "INVOKE", remap = false,
        target = "Lcom/mojang/brigadier/exceptions/CommandSyntaxException;getRawMessage()Lcom/mojang/brigadier/Message;"))
    private com.mojang.brigadier.Message foolproof$unknownCommandMessage(com.mojang.brigadier.exceptions.CommandSyntaxException exception) {
        if (exception.getType() == com.mojang.brigadier.exceptions.CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand())
            return Component.literal("Unknown command! You may not have permission to use commands");
        return exception.getRawMessage();
    }
    *///?}
}
