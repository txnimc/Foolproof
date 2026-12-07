package toni.foolproof;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import toni.foolproof.platform.Platform;

/** What this player has already been told, kept in foolproof.json in the game folder (client only). */
public class FoolproofPersistentData {
    private static long timeStarted = System.currentTimeMillis();

    public int playtime;
    public final Set<String> seenWarnings = new HashSet<>();

    private static Path file() {
        return Platform.get().gameDir().resolve("foolproof.json");
    }

    public synchronized void save() {
        long now = System.currentTimeMillis();
        playtime += (int) ((now - timeStarted) / 1000);
        timeStarted = now;
        try {
            JsonObject json = new JsonObject();
            json.addProperty("playtime", playtime);
            JsonArray seen = new JsonArray();
            seenWarnings.forEach(seen::add);
            json.add("seenWarnings", seen);
            Files.writeString(file(), json.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Foolproof.LOG.error("Failed to save Foolproof's foolproof.json", e);
        }
    }

    public static FoolproofPersistentData load() {
        FoolproofPersistentData data = new FoolproofPersistentData();
        if (!Files.isRegularFile(file())) return data;
        try (Reader reader = Files.newBufferedReader(file(), StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("playtime")) data.playtime = json.get("playtime").getAsInt();
            if (json.has("seenWarnings")) json.getAsJsonArray("seenWarnings").forEach(e -> data.seenWarnings.add(e.getAsString()));
        } catch (Exception e) {
            Foolproof.LOG.error("Failed to load Foolproof's foolproof.json, starting fresh", e);
        }
        return data;
    }
}
