package pl.movevisuals;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean santaHat = false;
    public boolean chinaHat = false;
    public boolean halo = false;
    public boolean wings = false;
    public boolean jumpCircles = false;
    public boolean killHologram = true;
    public boolean mobHologram = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("movevisuals.json");
    private static final Gson GSON = new Gson();

    public static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(FILE), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) {
            return new Config();
        }
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
