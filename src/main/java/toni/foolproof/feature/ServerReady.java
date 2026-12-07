package toni.foolproof.feature;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import toni.foolproof.Foolproof;

/** Five seconds after a server started ticking, one clear line in its console (mixin/MinecraftServerMixin). */
public final class ServerReady {
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Foolproof server ready");
        thread.setDaemon(true);
        return thread;
    });
    public static volatile boolean announced;

    private ServerReady() {
    }

    public static void onServerStarted() {
        announced = false;
        SCHEDULER.schedule(() -> {
            System.out.println("[SERVER] The server is fully started and ready to join!");
            Foolproof.LOG.info("The server is fully started and ready to join!");
            announced = true;
        }, 5, TimeUnit.SECONDS);
    }
}
