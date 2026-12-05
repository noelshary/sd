package de.hitthrough;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

/** Kleines Einstellungsmenue (Standard-Taste: Rechte Shift-Taste). */
public class HitThroughScreen extends Screen {

    private final Screen parent;

    public HitThroughScreen(Screen parent) {
        super(Text.literal("Hit Through Blocks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        HitThroughConfig cfg = HitThroughConfig.get();

        int w = 200;
        int h = 20;
        int gap = 4;
        int x = this.width / 2 - w / 2;
        int y = this.height / 2 - 70;

        addDrawableChild(ButtonWidget.builder(enabledLabel(cfg), b -> {
            cfg.enabled = !cfg.enabled;
            b.setMessage(enabledLabel(cfg));
            HitThroughConfig.save();
        }).dimensions(x, y, w, h).build());

        addDrawableChild(ButtonWidget.builder(targetsLabel(cfg), b -> {
            cfg.targets = cfg.targets.next();
            b.setMessage(targetsLabel(cfg));
            HitThroughConfig.save();
        }).dimensions(x, y + (h + gap), w, h).build());

        addDrawableChild(ButtonWidget.builder(reachLabel(cfg), b -> {
            cfg.cycleReach();
            b.setMessage(reachLabel(cfg));
            HitThroughConfig.save();
        }).dimensions(x, y + 2 * (h + gap), w, h).build());

        addDrawableChild(ButtonWidget.builder(hitboxLabel(cfg), b -> {
            cfg.showHitbox = !cfg.showHitbox;
            b.setMessage(hitboxLabel(cfg));
            HitThroughConfig.save();
        }).dimensions(x, y + 3 * (h + gap), w, h).build());

        addDrawableChild(ButtonWidget.builder(weaponLabel(cfg), b -> {
            cfg.weaponOnly = !cfg.weaponOnly;
            b.setMessage(weaponLabel(cfg));
            HitThroughConfig.save();
        }).dimensions(x, y + 4 * (h + gap), w, h).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
                .dimensions(x, y + 5 * (h + gap) + 8, w, h).build());
    }

    private static Text enabledLabel(HitThroughConfig cfg) {
        return Text.literal("Durch Blöcke schlagen: ").append(onOff(cfg.enabled));
    }

    private static Text targetsLabel(HitThroughConfig cfg) {
        return Text.literal("Ziele: " + cfg.targets.label);
    }

    private static Text reachLabel(HitThroughConfig cfg) {
        String note = cfg.reach <= 3.05 ? " (Vanilla)" : (cfg.reach >= 3.85 ? " (Maximum)" : "");
        return Text.literal(String.format(Locale.ROOT, "Reichweite: %.1f Blöcke%s", cfg.reach, note));
    }

    private static Text hitboxLabel(HitThroughConfig cfg) {
        return Text.literal("Hitbox anzeigen: ").append(onOff(cfg.showHitbox));
    }

    private static Text weaponLabel(HitThroughConfig cfg) {
        return Text.literal("Nur mit Waffe in der Hand: ").append(onOff(cfg.weaponOnly));
    }

    private static Text onOff(boolean value) {
        return value
                ? Text.literal("AN").formatted(Formatting.GREEN)
                : Text.literal("AUS").formatted(Formatting.RED);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title,
                this.width / 2, this.height / 2 - 90, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        HitThroughConfig.save();
        if (this.client != null) {
            this.client.setScreen(parent);
        }
    }
}
