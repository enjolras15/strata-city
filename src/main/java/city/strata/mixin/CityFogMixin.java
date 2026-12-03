package city.strata.mixin;

import city.strata.CityChunkGenerator;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
abstract class CityFogMixin {
    @Inject(method = "applyFog", at = @At("RETURN"))
    private static void applyCityHaze(Camera camera, BackgroundRenderer.FogType type, float distance,
                                      boolean thickFog, float tickDelta, CallbackInfo callback) {
        if (type != BackgroundRenderer.FogType.FOG_TERRAIN || thickFog
                || camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        Entity entity = camera.getFocusedEntity();
        if (entity == null || !CityChunkGenerator.hasCityAtmosphere(entity.getWorld().getDimensionKey().getValue())) return;
        if (entity instanceof LivingEntity living
                && (living.hasStatusEffect(StatusEffects.BLINDNESS) || living.hasStatusEffect(StatusEffects.DARKNESS))) return;

        // Leave foreground materials crisp; let distant piers and faﾃｧades dissolve into the biome fog.
        float end = Math.min(RenderSystem.getShaderFogEnd(), Math.min(distance, 310.0F));
        float start = Math.min(RenderSystem.getShaderFogStart(), Math.min(44.0F, end * 0.18F));
        RenderSystem.setShaderFogStart(start);
        RenderSystem.setShaderFogEnd(end);
    }
}
