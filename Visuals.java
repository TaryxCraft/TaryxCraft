package taryx;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;

/** Cosmetic effects that only you can see. */
public class Visuals {
    private static boolean wasGround = true;
    private static int age;

    static void tick(Minecraft mc) {
        var p = mc.player;
        var level = mc.level;
        if (p == null || level == null || mc.isPaused()) return;
        age++;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        var v = p.getDeltaMovement();
        if (TaryxClient.on("Trails") && v.x * v.x + v.z * v.z > 0.002) level.addParticle(ParticleTypes.END_ROD, x, y + 0.1, z, 0, 0, 0);
        if (TaryxClient.on("China Hat") && !mc.options.getCameraType().isFirstPerson() && age % 4 == 0) ring(level, x, y + p.getBbHeight() + 0.15, z, 0.45);
        if (TaryxClient.on("Jump Effects") && wasGround && !p.onGround() && v.y > 0) ring(level, x, y + 0.05, z, 0.7);
        wasGround = p.onGround();
        if (TaryxClient.on("Clear Weather")) {
            level.setRainLevel(0f);
            level.setThunderLevel(0f);
        }
    }

    private static void ring(net.minecraft.client.multiplayer.ClientLevel level, double x, double y, double z, double r) {
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            level.addParticle(ParticleTypes.CRIT, x + Math.cos(a) * r, y, z + Math.sin(a) * r, 0, 0, 0);
        }
    }
}
