// Java 21, friend list so the triggerbot skips them, persisted as JSON in config/
package ttb;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class FriendsStore {

    private final Set<String> names = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final Gson GSON = new Gson();
    private static final Path PATH = Path.of("config", "toxictrigger_friends.json");

    public static FriendsStore load() {
        FriendsStore store = new FriendsStore();
        try {
            if (Files.exists(PATH)) {
                String json = Files.readString(PATH);
                java.lang.reflect.Type type = new TypeToken<Set<String>>() {}.getType();
                Set<String> loaded = GSON.fromJson(json, type);
                if (loaded != null) store.names.addAll(loaded);
            }
        } catch (IOException | com.google.gson.JsonSyntaxException ignored) {
            // start empty rather than crash on a corrupt file
        }
        return store;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(names));
        } catch (IOException ignored) {
        }
    }

    public boolean isFriend(String name) {
        return names.contains(name.toLowerCase());
    }

    public void toggle(String name) {
        String n = name.toLowerCase();
        if (!names.remove(n)) names.add(n);
        save();
    }

    public Set<String> all() {
        return names;
    }
}
