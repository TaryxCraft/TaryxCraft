package taryx;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("taryxclient.json");

    static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Module[] saved = GSON.fromJson(Files.readString(FILE), Module[].class);
            for (Module s : saved) for (Module m : TaryxClient.MODULES) if (m.id.equals(s.id)) {
                m.enabled = s.enabled; m.x = s.x; m.y = s.y;
                m.noBg = s.noBg; m.a = s.a; m.b = s.b;
                m.scale = Math.max(0.5f, Math.min(3f, s.scale));
            }
        } catch (Exception e) { System.err.println("TaryxClient config load failed: " + e); }
    }

    static void save() {
        try { Files.writeString(FILE, GSON.toJson(TaryxClient.MODULES)); }
        catch (Exception e) { System.err.println("TaryxClient config save failed: " + e); }
    }
}
