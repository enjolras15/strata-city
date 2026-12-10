package city.strata.mixin;

import city.strata.CityLandmark;
import city.strata.Expedition;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Registries.class)
abstract class LandmarkRegistryMixin {
    @Inject(method = "bootstrap", at = @At(value = "INVOKE", target = "Lnet/minecraft/registry/Registries;freezeRegistries()V"))
    private static void registerLandmarks(CallbackInfo callback) {
        CityLandmark.register();
        Expedition.registerEntities();
    }
}
