package de.hitthrough;

import de.hitthrough.mixin.MinecraftClientAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Zeichnet die Hitboxen aller Ziele, die du gerade treffen kannst (Abstand Auge -> Hitbox
 * kleiner/gleich Reichweite), auch durch Waende. Gruen = in Reichweite, Rot = aktuelles Ziel.
 *
 * Nutzt die Gizmo-Zeichenfunktion von Minecraft (1.21.11). Falls das aus irgendeinem Grund
 * fehlschlaegt, schaltet sich die Anzeige selbst ab, statt das Spiel abstuerzen zu lassen.
 */
public final class HitboxRenderer {

    private static final Logger LOGGER = LoggerFactory.getLogger("hitthrough");

    private static final int COLOR_IN_REACH = 0xFF55FF55;
    private static final int COLOR_TARGET = 0xFFFF5555;
    private static final float LINE_WIDTH = 3.0F;
    /** Etwas laenger als ein Tick (50 ms), damit die Boxen nicht flackern. */
    private static final int LIFESPAN_MS = 60;

    private static boolean failed = false;

    private HitboxRenderer() {
    }

    public static void tick(MinecraftClient client) {
        HitThroughConfig cfg = HitThroughConfig.get();
        if (failed || !cfg.enabled || !cfg.showHitbox) return;

        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || player.isSpectator()) return;
        if (cfg.weaponOnly && !HitThroughConfig.isWeapon(player.getMainHandStack())) return;

        double reach = HitThroughConfig.effectiveReach(player);
        double reachSq = reach * reach;
        Vec3d eye = player.getEyePos();

        try {
            Box area = player.getBoundingBox().expand(reach + 1.0);
            List<LivingEntity> entities = client.world.getEntitiesByClass(LivingEntity.class, area, e -> true);

            var collector = ((MinecraftClientAccessor) (Object) client).hitthrough$getGizmoCollector();
            try (GizmoDrawing.CollectorScope ignored = GizmoDrawing.using(collector)) {
                for (LivingEntity e : entities) {
                    if (e == player || e.isSpectator() || !e.canHit() || !cfg.allows(e)) continue;

                    Box hitbox = e.getBoundingBox();
                    if (distanceSq(eye, hitbox) > reachSq) continue;

                    int color = (e == client.targetedEntity) ? COLOR_TARGET : COLOR_IN_REACH;
                    GizmoDrawing.box(hitbox, DrawStyle.stroked(color, LINE_WIDTH))
                            .ignoreOcclusion()
                            .withLifespan(LIFESPAN_MS);
                }
            }
        } catch (Throwable t) {
            failed = true;
            LOGGER.warn("Hitbox-Anzeige deaktiviert, da ein Fehler auftrat", t);
        }
    }

    /** Quadrierter Abstand vom Punkt zum naechsten Punkt der Box. */
    private static double distanceSq(Vec3d p, Box b) {
        double dx = Math.max(Math.max(b.minX - p.x, 0.0), p.x - b.maxX);
        double dy = Math.max(Math.max(b.minY - p.y, 0.0), p.y - b.maxY);
        double dz = Math.max(Math.max(b.minZ - p.z, 0.0), p.z - b.maxZ);
        return dx * dx + dy * dy + dz * dz;
    }
}
