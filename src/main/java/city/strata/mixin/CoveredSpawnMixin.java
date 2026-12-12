package city.strata.mixin;

import city.strata.CityChunkGenerator;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vanilla's heightmap search would send a new traveller to the roof of the ninth plate. */
@Mixin(ServerPlayerEntity.class)
abstract class CoveredSpawnMixin {
    @Inject(method = "moveToSpawn", at = @At("HEAD"), cancellable = true)
    private void startUnderTheRoof(ServerWorld world, CallbackInfo ci) {
        if (!(world.getChunkManager().getChunkGenerator() instanceof CityChunkGenerator city)
                || !city.hasLayers()) return;
        BlockPos start = world.getSpawnPos();
        if (!start.equals(city.entrance(world))) return;
        var player = (ServerPlayerEntity) (Object) this;
        // Respect later edits to the hall. If the whole room is blocked, fall back to vanilla.
        for (int r = 0; r <= 5; r++) {
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                BlockPos p = start.add(dx, 0, dz);
                if (world.getWorldBorder().contains(p) && world.getBlockState(p.down()).isSolidBlock(world, p.down())
                        && world.isAir(p) && world.isAir(p.up())) {
                    player.refreshPositionAndAngles(p.getX() + .5, p.getY(), p.getZ() + .5, world.getSpawnAngle(), 0);
                    ci.cancel();
                    return;
                }
            }
        }
    }
}
