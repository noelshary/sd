package de.hitthrough;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HitThroughClient implements ClientModInitializer {

    // Seit 1.21.9 ist die Kategorie ein Objekt statt eines Strings.
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("hitthrough", "main"));

    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        HitThroughConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitthrough.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitthrough.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            HitboxRenderer.tick(client);

            while (toggleKey.wasPressed()) {
                HitThroughConfig cfg = HitThroughConfig.get();
                cfg.enabled = !cfg.enabled;
                HitThroughConfig.save();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("Hit Through Blocks: " + (cfg.enabled ? "AN" : "AUS")),
                            true
                    );
                }
            }

            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HitThroughScreen(null));
                }
            }
        });
    }
}
