package taryx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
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
        // custom menus can be switched off under Options > Resource Packs
        FabricLoader.getInstance().getModContainer("taryxclient").ifPresent(mod ->
                ResourceLoader.registerBuiltinPack(Identifier.fromNamespaceAndPath("taryxclient", "menus"), mod,
                        Component.literal("TaryxClient Menus"), PackActivationType.DEFAULT_ENABLED));
        OPEN = KeyMappingHelper.registerKeyMapping(new KeyMapping("Open TaryxClient",
                InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_RSHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player != null && on("Toggle Sprint")) mc.options.keySprint.setDown(true);
            Visuals.tick(mc);
            while (OPEN.consumeClick()) if (mc.player != null) mc.setScreenAndShow(new MenuScreen());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("taryxclient", "hud"), (g, delta) -> {
            // the menu draws the screen elements itself while it is open
            if (!(Minecraft.getInstance().gui.screen() instanceof MenuScreen)) Hud.render(g);
        });
    }
}
