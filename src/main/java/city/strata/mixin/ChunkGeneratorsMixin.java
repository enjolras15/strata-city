package city.strata.mixin;

import city.strata.CityChunkGenerator;
import com.mojang.serialization.Codec;
import net.minecraft.registry.Registry;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGenerators;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGenerators.class)
abstract class ChunkGeneratorsMixin {
    @Inject(method = "registerAndGetDefault", at = @At("RETURN"))
    private static void registerCity(Registry<Codec<? extends ChunkGenerator>> registry,
                                     CallbackInfoReturnable<Codec<? extends ChunkGenerator>> callback) {
        for (CityChunkGenerator.Layout layout : CityChunkGenerator.Layout.values()) {
            Registry.register(registry, layout.id, layout.codec);
        }
    }
}
