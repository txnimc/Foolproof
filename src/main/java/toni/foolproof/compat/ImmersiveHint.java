package toni.foolproof.compat;

import net.minecraft.client.Minecraft;
import toni.immersivemessages.api.ImmersiveMessage;
import toni.lib.animation.Binding;
import toni.lib.animation.easing.EasingType;

/** Immersive Messages is optional: only loaded after checking that it is installed (feature/QuestsHint). */
public final class ImmersiveHint {
    private ImmersiveHint() {
    }

    /** Fades in 15 seconds after joining and out again 10 seconds later. */
    public static void show(String text) {
        var message = ImmersiveMessage.builder(26f, text);
        message.animation.transition(Binding.Alpha, 15f, 16f, 0.0F, 1.0F, EasingType.EaseOutSine);
        message.animation.transition(Binding.Alpha, 25f, 26f, 1.0F, 0.0F, EasingType.EaseOutSine);
        message.wrap();
        message.sendLocal(Minecraft.getInstance().player);
    }
}
