package taryx;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;

/** The feature list. Armor, potions and scoreboard come from other mods. */
public class Features {
    private static final List<Module> LIST = new ArrayList<>();

    private static Minecraft mc() { return Minecraft.getInstance(); }

    private static Module add(String cat, String id) {
        Module m = new Module(cat, id);
        int n = LIST.size();
        m.x = 4;
        m.y = 4 + 18 * n;
        LIST.add(m);
        return m;
    }

    private static void screen(String id, Supplier<String> text) { add("On Screen", id).text = text; }

    static Module[] all() {
        add("On Screen", "Keystrokes").y = 135;
        screen("CPS", () -> Hud.cps() + " CPS");
        screen("FPS", () -> mc().getFps() + " FPS");
        screen("Coordinates", () -> "XYZ " + mc().player.getBlockX() + " " + mc().player.getBlockY() + " " + mc().player.getBlockZ());
        screen("Ping", () -> {
            var c = mc().getConnection();
            var info = c == null ? null : c.getPlayerInfo(mc().player.getUUID());
            return info == null ? "Ping -" : "Ping " + info.getLatency() + " ms";
        });
        screen("Direction", () -> "Facing " + mc().player.getDirection().getName());
        screen("Speedometer", () -> {
            var v = mc().player.getDeltaMovement();
            return String.format("%.1f blocks/s", Math.sqrt(v.x * v.x + v.z * v.z) * 20);
        });

        add("Movement", "Toggle Sprint").toggle = on -> { if (!on) mc().options.keySprint.setDown(false); };
        add("Movement", "Auto Jump").toggle = on -> { mc().options.autoJump().set(on); mc().options.save(); };

        add("Visuals", "Trails");
        add("Visuals", "China Hat");
        add("Visuals", "Jump Effects");
        add("Visuals", "Clear Weather");
        add("Visuals", "No Damage Tilt").toggle = on -> { mc().options.damageTiltStrength().set(on ? 0.0 : 1.0); mc().options.save(); };

        Module theme = add("Hidden", "Theme");
        theme.x = 0;
        return LIST.toArray(new Module[0]);
    }
}
