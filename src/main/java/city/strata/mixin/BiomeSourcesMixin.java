package city.strata.mixin;

import city.strata.DistrictBiomeSource;
import com.mojang.serialization.Codec;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.BiomeSources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeSources.class)
abstract class BiomeSourcesMixin {
    @Inject(method = "registerAndGetDefault", at = @At("RETURN"))
    private static void registerDistricts(Registry<Codec<? extends BiomeSource>> registry,
            CallbackInfoReturnable<Codec<? extends BiomeSource>> callback) {
        Registry.register(registry, new Identifier("stratacity", "districts"), DistrictBiomeSource.CODEC);
    }
}
