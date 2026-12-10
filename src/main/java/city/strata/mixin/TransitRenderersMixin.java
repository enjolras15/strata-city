package city.strata.mixin;

import city.strata.Expedition;
import city.strata.TransitRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.client.render.entity.EntityRenderers;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderers.class)
abstract class TransitRenderersMixin {
    @Shadow private static <T extends Entity> void register(EntityType<? extends T> type, EntityRendererFactory<T> factory) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void registerVehicles(CallbackInfo callback) {
        register(Expedition.TRACK_TYPE, TransitRenderer::new);
        register(Expedition.SEAT_TYPE, EmptyEntityRenderer::new);
        register(Expedition.CAR_TYPE, TransitRenderer::new);
        register(Expedition.FREIGHT_TYPE, TransitRenderer::new);
        register(Expedition.ROUND_TYPE, context -> new FlyingItemEntityRenderer<>(context, 0.32F, false));
    }
}
