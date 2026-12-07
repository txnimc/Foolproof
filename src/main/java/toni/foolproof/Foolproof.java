package toni.foolproof;

import toni.foolproof.config.AllConfigs;
import toni.foolproof.platform.Platform;
import toni.foolproof.playtest.PlaytestBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class Foolproof {
    public static final String MOD_ID = "foolproof";
    public static final String NAME = "Foolproof";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    /** Set by the client: what to do when a server (the integrated one) stops. */
    static volatile Runnable onServerStopping = () -> { };

    private Foolproof() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        AllConfigs.register();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }

    /** mixin/MinecraftServerMixin. */
    public static void onServerStopping() {
        onServerStopping.run();
    }
}
