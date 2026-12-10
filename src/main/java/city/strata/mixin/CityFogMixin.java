package city.strata.mixin;

import city.strata.CityChunkGenerator;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.CameraSubmersionType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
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

        World world = entity.getWorld();
        BlockPos eye = camera.getBlockPos();
        float snow = world.getRainGradient(tickDelta);
        if (snow > 0 && (!world.isChunkLoaded(eye) || world.getBiome(eye).value().getPrecipitation(eye) != Biome.Precipitation.SNOW
                || eye.getY() < world.getTopY(Heightmap.Type.MOTION_BLOCKING, eye.getX(), eye.getZ()))) snow = 0;
        // Clear air reaches beyond the farthest drawn corner. Snow softens the distant skyline.
        RenderSystem.setShaderFogStart(distance * MathHelper.lerp(snow, 2.0F, 0.58F));
        RenderSystem.setShaderFogEnd(distance * MathHelper.lerp(snow, 2.1F, 1.12F));
    }
}
