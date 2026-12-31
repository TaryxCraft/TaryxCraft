package taryx;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Every feature is one line here. Add your own with hud(...). */
public class Features {
    private static final List<Module> LIST = new ArrayList<>();
    private static final long START = System.currentTimeMillis();

    private static final String COMBAT = "|CPS|Health Target|Attack Cooldown|Target|Totems|Arrows|Pearls|Golden Apples|Crosshair|Combo|Combo Reset|Last Hit|Hit Count|Target Name|Target Armor|Target Distance|Shield|Enchantments|";
    private static final String MOVEMENT = "|Keystrokes|Direction|Angle|Speed|Sprint Status|Toggle Sprint|Toggle Sneak|Jumps|Vertical Speed|Fall Distance|Distance|No View Bobbing|No FOV Effects|No Screen Wobble|No Hurt Tilt|";

    private static Minecraft mc() { return Minecraft.getInstance(); }

    private static Module add(String cat, String id) {
        String column = COMBAT.contains("|" + id + "|") ? "Combat" : MOVEMENT.contains("|" + id + "|") ? "Movement"
                : cat.equals("Boost") || cat.equals("Extra") ? "Misc" : "Player";
        Module m = new Module(column, id);
        int n = LIST.size();
        m.x = 4 + 110 * (n / 12);
        m.y = 4 + 18 * (n % 12);
        LIST.add(m);
        return m;
    }

    private static void hud(String cat, String id, Supplier<String> text) { add(cat, id).text = text; }

    private static <T> void option(String id, Supplier<OptionInstance<T>> o, T on, T off) {
        add("Boost", id).toggle = enabled -> {
            o.get().set(enabled ? on : off);
            mc().options.save();
        };
    }

    private static void setting(String id, Consumer<Boolean> action) { add("Extra", id).toggle = action; }

    static Module[] all() {
        hud("HUD", "FPS", () -> mc().getFps() + " FPS");
        hud("HUD", "CPS", () -> Hud.cps() + " CPS");
        hud("HUD", "Coordinates", () -> "XYZ " + mc().player.getBlockX() + " " + mc().player.getBlockY() + " " + mc().player.getBlockZ());
        add("HUD", "Keystrokes");
        hud("HUD", "Direction", () -> "Facing " + mc().player.getDirection().getName());
        hud("HUD", "Angle", () -> String.format("Yaw %.0f Pitch %.0f", ((mc().player.getYRot() % 360) + 360) % 360, mc().player.getXRot()));
        hud("HUD", "Speed", () -> {
            var v = mc().player.getDeltaMovement();
            return String.format("%.1f blocks/s", Math.sqrt(v.x * v.x + v.z * v.z) * 20);
        });
        hud("HUD", "Ping", () -> {
            var c = mc().getConnection();
            var info = c == null ? null : c.getPlayerInfo(mc().player.getUUID());
            return info == null ? "Ping -" : "Ping " + info.getLatency() + " ms";
        });
        hud("HUD", "Server", () -> mc().getCurrentServer() == null ? "Singleplayer" : mc().getCurrentServer().ip);
        hud("HUD", "Players Online", () -> "Online " + (mc().getConnection() == null ? 1 : mc().getConnection().getOnlinePlayers().size()));
        hud("HUD", "Memory", () -> {
            Runtime r = Runtime.getRuntime();
            return "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB";
        });
        hud("HUD", "Clock", () -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        hud("HUD", "Date", () -> LocalDate.now().toString());
        hud("HUD", "Watermark", () -> "TARYX CLIENT");

        hud("PvP", "Health", () -> String.format("HP %.1f / %.0f", mc().player.getHealth(), mc().player.getMaxHealth()));
        hud("PvP", "Absorption", () -> String.format("Absorb %.1f", mc().player.getAbsorptionAmount()));
        hud("PvP", "Armor Points", () -> "Armor " + mc().player.getArmorValue());
        hud("PvP", "Helmet", () -> "Head: " + item(mc().player.getItemBySlot(EquipmentSlot.HEAD)));
        hud("PvP", "Chestplate", () -> "Chest: " + item(mc().player.getItemBySlot(EquipmentSlot.CHEST)));
        hud("PvP", "Leggings", () -> "Legs: " + item(mc().player.getItemBySlot(EquipmentSlot.LEGS)));
        hud("PvP", "Boots", () -> "Feet: " + item(mc().player.getItemBySlot(EquipmentSlot.FEET)));
        hud("PvP", "Held Item", () -> "Hand: " + item(mc().player.getMainHandItem()));
        hud("PvP", "Offhand", () -> "Off: " + item(mc().player.getOffhandItem()));
        hud("PvP", "Potion Effects", Features::effects);
        hud("PvP", "Attack Cooldown", () -> "Attack " + (int) (mc().player.getAttackStrengthScale(0f) * 100) + "%");
        hud("PvP", "Totems", () -> "Totems " + count(Items.TOTEM_OF_UNDYING));
        hud("PvP", "Arrows", () -> "Arrows " + count(Items.ARROW));
        hud("PvP", "Pearls", () -> "Pearls " + count(Items.ENDER_PEARL));
        hud("PvP", "Golden Apples", () -> "Gapples " + count(Items.GOLDEN_APPLE));
        hud("PvP", "Target", Features::target);

        hud("World", "Biome", () -> mc().level.getBiome(mc().player.blockPosition()).getRegisteredName().replace("minecraft:", ""));
        hud("World", "Light Level", () -> "Light " + mc().level.getMaxLocalRawBrightness(mc().player.blockPosition()));
        hud("World", "World Days", () -> "Day " + mc().level.getGameTime() / 24000);
        hud("World", "Chunk", () -> "Chunk " + (mc().player.getBlockX() >> 4) + " " + (mc().player.getBlockZ() >> 4));
        hud("World", "Food", () -> "Food " + mc().player.getFoodData().getFoodLevel());
        hud("World", "Saturation", () -> String.format("Saturation %.1f", mc().player.getFoodData().getSaturationLevel()));
        hud("World", "Experience", () -> "Level " + mc().player.experienceLevel);
        hud("World", "Air", () -> "Air " + Math.max(0, mc().player.getAirSupply() / 20) + "s");
        hud("World", "Sprint Status", () -> mc().player.isSprinting() ? "Sprinting" : mc().player.isCrouching() ? "Sneaking" : "Walking");
        hud("World", "Play Timer", () -> {
            long s = (System.currentTimeMillis() - START) / 1000;
            return String.format("%02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
        });
        hud("World", "Looking At", Features::block);

        option("Low Distance", () -> mc().options.renderDistance(), 6, 12);
        option("Low Simulation", () -> mc().options.simulationDistance(), 5, 12);
        option("Near Entities", () -> mc().options.entityDistanceScaling(), 0.5, 1.0);
        option("No Shadows", () -> mc().options.entityShadows(), false, true);
        option("No Smooth Light", () -> mc().options.ambientOcclusion(), false, true);
        option("No Biome Blend", () -> mc().options.biomeBlendRadius(), 0, 2);
        option("VSync Off", () -> mc().options.enableVsync(), false, true);
        option("No View Bobbing", () -> mc().options.bobView(), false, true);
        option("No FOV Effects", () -> mc().options.fovEffectScale(), 0.0, 1.0);
        option("No Screen Wobble", () -> mc().options.screenEffectScale(), 0.0, 1.0);
        option("No Hurt Tilt", () -> mc().options.damageTiltStrength(), 0.0, 1.0);
        option("No Darkness Pulse", () -> mc().options.darknessEffectScale(), 0.0, 1.0);
        option("No Item Glint", () -> mc().options.glintStrength(), 0.0, 0.75);
        option("No Menu Blur", () -> mc().options.menuBackgroundBlurriness(), 0, 5);

        setting("Toggle Sprint", on -> { if (!on) mc().options.keySprint.setDown(false); });
        setting("Crosshair", on -> {});
        setting("Cinematic Camera", on -> mc().options.smoothCamera = on);
        setting("Hide HUD (Record)", on -> {});

        hud("PvP", "Combo", () -> "Combo " + Tracker.combo);
        hud("PvP", "Combo Reset", () -> String.format("Reset %.1fs", Math.max(0, 3000 - (System.currentTimeMillis() - Tracker.lastHit)) / 1000.0));
        hud("PvP", "Last Hit", () -> Tracker.lastHit == 0 ? "No hits yet" : "Last hit " + (System.currentTimeMillis() - Tracker.lastHit) / 1000 + "s ago");
        hud("PvP", "Hit Count", () -> "Hits " + Tracker.hits);
        hud("PvP", "Target Name", () -> looked() == null ? "No target" : looked().getName().getString());
        hud("PvP", "Target Armor", () -> looked() == null ? "No target" : "Target armor " + looked().getArmorValue());
        hud("PvP", "Target Distance", () -> looked() == null ? "No target" : String.format("%.1f blocks", mc().player.distanceTo(looked())));
        hud("PvP", "Shield", () -> mc().player.getOffhandItem().getItem() == Items.SHIELD ? "Shield " + item(mc().player.getOffhandItem()) : "No shield");
        hud("PvP", "Enchantments", () -> {
            var enchants = mc().player.getMainHandItem().getEnchantments();
            StringBuilder out = new StringBuilder();
            for (var h : enchants.keySet()) out.append(h.getRegisteredName().replace("minecraft:", "")).append(' ').append(enchants.getLevel(h)).append("  ");
            return out.isEmpty() ? "No enchants" : out.toString().trim();
        });
        hud("HUD", "Jumps", () -> "Jumps " + Tracker.jumps);
        hud("HUD", "Vertical Speed", () -> String.format("Vertical %.1f", mc().player.getDeltaMovement().y * 20));
        hud("HUD", "Fall Distance", () -> String.format("Fall %.1f", (double) mc().player.fallDistance));
        hud("HUD", "Distance", () -> String.format("Travelled %.0f", Tracker.distance));
        hud("HUD", "Deaths", () -> "Deaths " + Tracker.deaths);
        hud("HUD", "XP Progress", () -> "XP " + (int) (mc().player.experienceProgress * 100) + "%");
        hud("HUD", "Dimension", () -> mc().level.dimension().toString().replaceAll(".*[:/ ]", "").replace("]", ""));
        hud("HUD", "Held Count", () -> "Count " + mc().player.getMainHandItem().getCount());
        setting("Toggle Sneak", on -> { if (!on) mc().options.keyShift.setDown(false); });
        option("FPS Limit 120", () -> mc().options.framerateLimit(), 120, 260);
        Module theme = add("Hidden", "Theme");
        theme.cat = "Hidden";
        theme.x = 0;

        for (Module m : LIST) if (m.id.equals("FPS") || m.id.equals("CPS") || m.id.equals("Coordinates") || m.id.equals("Keystrokes")) m.enabled = true;
        return LIST.toArray(new Module[0]);
    }

    private static LivingEntity looked() {
        return mc().hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity e ? e : null;
    }

    private static String item(ItemStack s) {
        if (s.isEmpty()) return "-";
        String name = s.getHoverName().getString();
        if (s.isDamageableItem()) return name + " " + (s.getMaxDamage() - s.getDamageValue());
        return name + " x" + s.getCount();
    }

    private static int count(Item item) {
        var inv = mc().player.getInventory();
        int total = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).getItem() == item) total += inv.getItem(i).getCount();
        return total;
    }

    private static String effects() {
        StringBuilder out = new StringBuilder();
        for (MobEffectInstance e : mc().player.getActiveEffects()) {
            if (!out.isEmpty()) out.append(", ");
            out.append(e.getEffect().value().getDisplayName().getString()).append(' ').append(e.getAmplifier() + 1)
               .append(" (").append(e.isInfiniteDuration() ? "-" : e.getDuration() / 20 + "s").append(')');
        }
        return out.isEmpty() ? "No effects" : out.toString();
    }

    private static String target() {
        if (mc().hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity e)
            return String.format("%s %.1f HP", e.getName().getString(), e.getHealth());
        return "No target";
    }

    private static String block() {
        if (mc().hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
            return mc().level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
        return "-";
    }
}
