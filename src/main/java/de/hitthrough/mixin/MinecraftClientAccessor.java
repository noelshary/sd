package de.hitthrough.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.world.debug.gizmo.GizmoCollectorImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {

    @Accessor("gizmoCollector")
    GizmoCollectorImpl hitthrough$getGizmoCollector();
}
