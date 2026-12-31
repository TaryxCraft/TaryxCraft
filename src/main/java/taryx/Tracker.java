package taryx;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

/** Counts things for the info displays. It only watches, never acts. */
public class Tracker {
    static int combo, hits, jumps, deaths;
    static long lastHit;
    static double distance;
    private static double lastX, lastZ;
    private static boolean wasGround, wasDead;

    static void start() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide()) {
                combo++; hits++;
                lastHit = System.currentTimeMillis();
            }
            return InteractionResult.PASS;
        });
    }

    static void tick(Minecraft mc) {
        if (System.currentTimeMillis() - lastHit > 3000) combo = 0;
        var p = mc.player;
        if (p == null) return;
        double d = Math.hypot(p.getX() - lastX, p.getZ() - lastZ);
        if (d < 10) distance += d;
        lastX = p.getX(); lastZ = p.getZ();
        if (wasGround && !p.onGround() && p.getDeltaMovement().y > 0) jumps++;
        wasGround = p.onGround();
        if (p.isDeadOrDying() && !wasDead) deaths++;
        wasDead = p.isDeadOrDying();
    }
}
