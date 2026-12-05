package de.hitthrough;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen, gespeichert in config/hitthrough.json. */
public class HitThroughConfig {

    public enum Targets {
        ALL("Alle Lebewesen"),
        PLAYERS("Nur Spieler"),
        MOBS("Nur Mobs");

        public final String label;

        Targets(String label) {
            this.label = label;
        }

        public Targets next() {
            Targets[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    public boolean enabled = true;
    public Targets targets = Targets.ALL;
    /** Wenn an: nur durchschlagen, solange Schwert/Axt/Mace/Dreizack in der Haupthand ist. */
    public boolean weaponOnly = false;

    private static final Logger LOGGER = LoggerFactory.getLogger("hitthrough");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static HitThroughConfig instance = new HitThroughConfig();

    public static HitThroughConfig get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("hitthrough.json");
    }

    public static void load() {
        Path p = path();
        if (!Files.exists(p)) {
            save();
            return;
        }
        try (Reader r = Files.newBufferedReader(p)) {
            HitThroughConfig loaded = GSON.fromJson(r, HitThroughConfig.class);
            if (loaded != null) {
                if (loaded.targets == null) loaded.targets = Targets.ALL;
                instance = loaded;
            }
        } catch (Exception e) {
            LOGGER.warn("Konnte hitthrough.json nicht lesen, nutze Standardwerte", e);
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            LOGGER.warn("Konnte hitthrough.json nicht speichern", e);
        }
    }

    public boolean allows(Entity e) {
        return switch (targets) {
            case ALL -> true;
            case PLAYERS -> e instanceof PlayerEntity;
            case MOBS -> !(e instanceof PlayerEntity);
        };
    }

    public static boolean isWeapon(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS)
                || stack.isIn(ItemTags.AXES)
                || stack.isOf(Items.MACE)
                || stack.isOf(Items.TRIDENT);
    }
}
