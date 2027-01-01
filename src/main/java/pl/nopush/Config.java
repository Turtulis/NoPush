package pl.nopush;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean enabled = true;
    public boolean entities = true;
    public boolean liquids = true;
    public boolean blocks = true;
    public boolean hud = true;

    public static Config get = new Config();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nopush.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config loaded = GSON.fromJson(Files.readString(file()), Config.class);
                if (loaded != null) get = loaded;
            }
        } catch (Exception e) {
            System.err.println("[NoPush] Blad odczytu configu: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(get));
        } catch (Exception e) {
            System.err.println("[NoPush] Blad zapisu configu: " + e.getMessage());
        }
    }
}
