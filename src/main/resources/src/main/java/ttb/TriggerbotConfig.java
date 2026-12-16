// Java 21, persisted settings for the triggerbot, loaded/saved as JSON in config/
package ttb;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TriggerbotConfig {

    public boolean enabled = true;
    public int minDelayMs = 80;        // uncalibrated
    public int maxDelayMs = 150;       // uncalibrated
    public float reachDistance = 3.0f; // vanilla default reach, not a guess
    public boolean onlyRealPlayers = true;
    public boolean requireWeaponInHand = false;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = Path.of("config", "toxictrigger.json");

    public static TriggerbotConfig load() {
        try {
            if (Files.exists(PATH)) {
                String json = Files.readString(PATH);
                TriggerbotConfig cfg = GSON.fromJson(json, TriggerbotConfig.class);
                if (cfg != null) return cfg.sanitized();
            }
        } catch (IOException | com.google.gson.JsonSyntaxException ignored) {
            // falls through to defaults below; never crash the client over a bad config file
        }
        return new TriggerbotConfig();
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(sanitized()));
        } catch (IOException ignored) {
            // config just won't persist this session; not fatal
        }
    }

    // code validates before use: clamp everything to sane bounds instead of trusting the file or the GUI input
    private TriggerbotConfig sanitized() {
        minDelayMs = Math.max(10, Math.min(minDelayMs, 5000));
        maxDelayMs = Math.max(minDelayMs, Math.min(maxDelayMs, 5000));
        reachDistance = Math.max(1.0f, Math.min(reachDistance, 6.0f));
        return this;
    }
}
