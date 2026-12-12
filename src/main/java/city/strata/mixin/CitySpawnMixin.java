package city.strata.mixin;

import city.strata.CityChunkGenerator;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.level.ServerWorldProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MinecraftServer.class)
abstract class CitySpawnMixin {
    // Pick the covered rail hall or the legacy eighth shelf on first creation, before vanilla places any bonus chest.
    @Redirect(method = "setupSpawn", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/ServerWorldProperties;setSpawnPos(Lnet/minecraft/util/math/BlockPos;F)V"))
    private static void setCityEntrance(ServerWorldProperties target, BlockPos pos, float angle, ServerWorld world,
                                       ServerWorldProperties properties, boolean bonusChest, boolean debug) {
        if (!debug && world.getChunkManager().getChunkGenerator() instanceof CityChunkGenerator city && city.usesTowerDistricts()) {
            target.setSpawnPos(city.hasLayers() ? city.entrance(world) : new BlockPos(0, 1233, 214),
                    city.hasSnowmelt() ? 0.0F : 180.0F);
        } else {
            target.setSpawnPos(pos, angle);
        }
    }
}
