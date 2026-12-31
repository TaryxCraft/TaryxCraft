package taryx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLScancode;

public class TaryxClient implements ClientModInitializer {
    static final Module[] MODULES = Features.all();
    static KeyMapping OPEN;

    static Module get(String id) {
        for (Module m : MODULES) if (m.id.equals(id)) return m;
        throw new IllegalArgumentException(id);
    }

    static boolean on(String id) { return get(id).enabled; }

    @Override
    public void onInitializeClient() {
        Config.load();
        Tracker.start();
        OPEN = KeyMappingHelper.registerKeyMapping(new KeyMapping("Open TaryxClient",
                InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Tracker.tick(mc);
            if (mc.player != null && on("Toggle Sneak")) mc.options.keyShift.setDown(true);
            if (mc.player != null && on("Toggle Sprint")) mc.options.keySprint.setDown(true);
            if (on("Cinematic Camera")) mc.options.smoothCamera = true;
            while (OPEN.consumeClick()) if (mc.player != null) mc.setScreenAndShow(new MenuScreen());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("taryxclient", "hud"), (g, delta) -> {
            // the menu draws the HUD itself while it is open
            if (!(net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof MenuScreen)) Hud.render(g);
        });
    }
}
