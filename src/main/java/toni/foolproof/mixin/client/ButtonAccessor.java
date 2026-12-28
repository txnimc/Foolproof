package toni.foolproof.mixin.client;

//? if <1.17 {
/*import net.minecraft.client.gui.components.Button;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Button.class)
public interface ButtonAccessor {
    @Accessor("onPress")
    Button.OnPress foolproof$getOnPress();

    @Mutable
    @Accessor("onPress")
    void foolproof$setOnPress(Button.OnPress onPress);
}
*///?}
