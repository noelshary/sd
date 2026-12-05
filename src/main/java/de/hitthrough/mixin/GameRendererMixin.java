package de.hitthrough.mixin;

import de.hitthrough.HitThroughConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla zielt auf den ersten Treffer entlang des Blickstrahls. Ist das ein Block,
 * wird ein Gegner dahinter ignoriert. Hier wird nach dem Vanilla-Zielen nochmal
 * OHNE Bloecke nach einem Lebewesen gesucht (mit der Reichweite aus dem Menue)
 * und als Ziel gesetzt.
 *
 * Der (Vanilla-)Server prueft bei Angriffen nur die Distanz (Reichweite + 1.0),
 * nicht die Sichtlinie, daher reicht diese reine Client-Aenderung.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Shadow @Final private MinecraftClient client;

    @Inject(method = "updateCrosshairTarget", at = @At("RETURN"))
    private void hitthrough$targetThroughBlocks(float tickProgress, CallbackInfo ci) {
        HitThroughConfig cfg = HitThroughConfig.get();
        if (!cfg.enabled) return;

        ClientPlayerEntity player = client.player;
        Entity camera = client.getCameraEntity();
        if (player == null || camera == null || client.world == null) return;
        if (player.isSpectator()) return;
        if (cfg.weaponOnly && !HitThroughConfig.isWeapon(player.getMainHandStack())) return;

        // Nur eingreifen, wenn Vanilla gerade auf einen Block zielt.
        HitResult current = client.crosshairTarget;
        if (current == null || current.getType() != HitResult.Type.BLOCK) return;

        double range = HitThroughConfig.effectiveReach(player);
        Vec3d start = camera.getCameraPosVec(tickProgress);
        Vec3d look = camera.getRotationVec(tickProgress);
        Vec3d end = start.add(look.multiply(range));
        Box box = camera.getBoundingBox().stretch(look.multiply(range)).expand(1.0, 1.0, 1.0);

        EntityHitResult hit = ProjectileUtil.raycast(
                camera, start, end, box,
                e -> e instanceof LivingEntity && !e.isSpectator() && e.canHit() && cfg.allows(e),
                range * range
        );
        if (hit == null) return;

        // Gegner liegt VOR dem Block (nur ausserhalb der Vanilla-Reichweite)? Dann nichts aendern,
        // sonst wuerde die Mod Reichweite ohne Block dazwischen geben.
        double blockDistSq = current.getPos().squaredDistanceTo(start);
        double entityDistSq = hit.getPos().squaredDistanceTo(start);
        if (entityDistSq < blockDistSq) return;

        client.crosshairTarget = hit;
        client.targetedEntity = hit.getEntity();
    }
}
