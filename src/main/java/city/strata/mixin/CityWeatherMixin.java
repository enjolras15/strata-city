package city.strata.mixin;

import city.strata.CityChunkGenerator;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.intprovider.IntProvider;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerWorld.class)
abstract class CityWeatherMixin {
    @Unique private static final IntProvider CITY_CLEAR = UniformIntProvider.create(2400, 6000);
    @Unique private static final IntProvider CITY_SNOW = UniformIntProvider.create(4800, 9600);

    @Unique private boolean usesCityWeather() {
        ServerWorld world = (ServerWorld) (Object) this;
        return world.getChunkManager().getChunkGenerator() instanceof CityChunkGenerator city && city.usesTowerDistricts();
    }

    @Redirect(method = "tickWeather", at = @At(value = "FIELD",
        target = "Lnet/minecraft/server/world/ServerWorld;CLEAR_WEATHER_DURATION_PROVIDER:Lnet/minecraft/util/math/intprovider/IntProvider;"))
    private IntProvider chooseClearInterval() {
        return usesCityWeather() ? CITY_CLEAR : ServerWorld.CLEAR_WEATHER_DURATION_PROVIDER;
    }

    @Redirect(method = "tickWeather", at = @At(value = "FIELD",
        target = "Lnet/minecraft/server/world/ServerWorld;RAIN_WEATHER_DURATION_PROVIDER:Lnet/minecraft/util/math/intprovider/IntProvider;"))
    private IntProvider chooseSnowInterval() {
        return usesCityWeather() ? CITY_SNOW : ServerWorld.RAIN_WEATHER_DURATION_PROVIDER;
    }
}
