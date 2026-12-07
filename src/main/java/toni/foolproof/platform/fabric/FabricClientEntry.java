package toni.foolproof.platform.fabric;

//? fabric {
import toni.foolproof.FoolproofClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FoolproofClient.init();
    }
}
//?}
