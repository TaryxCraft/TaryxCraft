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
    static final Module[] MODULES = {
        new Module("FPS", 4, 4), new Module("CPS", 4, 24),
        new Module("Coordinates", 4, 44), new Module("Keystrokes", 4, 66)
    };
    static KeyMapping OPEN;

    @Override
    public void onInitializeClient() {
        Config.load();
        OPEN = KeyMappingHelper.registerKeyMapping(new KeyMapping("Open TaryxClient",
                InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.consumeClick()) if (mc.player != null) mc.setScreenAndShow(new MenuScreen());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("taryxclient", "hud"), (g, delta) -> {
            // the menu draws the HUD itself while it is open
            if (!(net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof MenuScreen)) Hud.render(g);
        });
    }
}
