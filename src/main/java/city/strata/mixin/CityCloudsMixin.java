package city.strata.mixin;

import city.strata.CityChunkGenerator;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
abstract class CityCloudsMixin {
    @Shadow private ClientWorld world;

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void skipCloudsInsideCity(CallbackInfo callback) {
        if (world != null && CityChunkGenerator.hasCityAtmosphere(world.getDimensionKey().getValue())) {
            callback.cancel();
        }
    }
}
