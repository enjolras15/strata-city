package city.strata;

/** Each ribbon has a continuous east-west spine. Tower spacing is independent of the plate edge. */
final class ContinentalCity {
    private static final int REGION = 15360;

    private ContinentalCity() {}

    static void column(long seed, int x, int z, Material[] out) {
        PlateCity.column(seed, x, z, out, PlateCity.Plan.CONTINENTAL);
    }

    static int halfWidth(int level) {
        return 6500 - 440 * level;
    }

    static int crossSection(long seed, int x, int z) {
        int ribbon = Math.floorDiv(z + REGION / 2, REGION);
        int axis = (int) (City.terrainNoise(seed, x, ribbon * 3167, 1800) * 420);
        int weathering = (int) (City.terrainNoise(seed ^ 7109, x, z, 240) * 78);
        return Math.abs(z - ribbon * REGION - axis) + weathering;
    }

    static int wellDistance(long seed, int x, int z, int dx, int dz) {
        // A stepped light court exposes several tiers even deep in the continent.
        if (dz < 132 || dz > 558 || Math.abs(dx) > 230) return Integer.MAX_VALUE;
        long block = City.hash(seed, x - dx, z - dz);
        int u = Math.abs(dx - ((int) (block & 63) - 32));
        int v = Math.abs(dz - 343 - ((int) (block >>> 6 & 15) - 8));
        int warp = (int) (City.terrainNoise(seed + 71, x, z, 34) * 5);
        return Math.max(u, v) + Math.min(u, v) / 4 + warp;
    }

    static int wellRadius(int level) {
        return level == 8 ? 166 : 24 + level * 10;
    }

    static int towerTop(long seed, int centerX, int centerZ) {
        int distance = crossSection(seed, centerX, centerZ) + 115;
        int level = PlateCity.LEVELS - 1;
        while (level >= 0 && distance > halfWidth(level)) level--;
        return level;
    }
}
