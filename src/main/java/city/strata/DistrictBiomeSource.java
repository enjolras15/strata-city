package city.strata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;

public final class DistrictBiomeSource extends BiomeSource {
    public static final Codec<DistrictBiomeSource> CODEC = RecordCodecBuilder.create(i -> i.group(
        Biome.REGISTRY_CODEC.fieldOf("coast").forGetter(s -> s.coast),
        Biome.REGISTRY_CODEC.fieldOf("housing").forGetter(s -> s.housing),
        Biome.REGISTRY_CODEC.fieldOf("works").forGetter(s -> s.works),
        Biome.REGISTRY_CODEC.fieldOf("snowfield").forGetter(s -> s.snowfield)
    ).apply(i, DistrictBiomeSource::new));

    private final RegistryEntry<Biome> coast, housing, works, snowfield;
    private volatile Long networkSeed;

    private DistrictBiomeSource(RegistryEntry<Biome> coast, RegistryEntry<Biome> housing,
                                RegistryEntry<Biome> works, RegistryEntry<Biome> snowfield) {
        this.coast = coast;
        this.housing = housing;
        this.works = works;
        this.snowfield = snowfield;
    }

    @Override protected Codec<? extends BiomeSource> getCodec() { return CODEC; }
    @Override protected Stream<RegistryEntry<Biome>> biomeStream() { return Stream.of(coast, housing, works, snowfield); }

    DistrictBiomeSource forNewWorld() {
        return new DistrictBiomeSource(coast, housing, works, snowfield);
    }

    void useTowerNetwork(long seed) { networkSeed = seed; }

    @Override
    public RegistryEntry<Biome> getBiome(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler sampler) {
        int px = x * 4, py = y * 4, pz = z * 4;
        Long seed = networkSeed;
        int level = Math.min(PlateCity.LEVELS - 1, (py - 68) / 160);
        PlateCity.District district = seed == null || py < 68 ? PlateCity.district(px, py, pz)
            : TowerNetwork.at(seed, px, pz).district(level, px, pz);
        return switch (district) {
            case COAST -> coast;
            case HOUSING -> housing;
            case WORKS -> works;
            case SNOWFIELD -> snowfield;
        };
    }
}
