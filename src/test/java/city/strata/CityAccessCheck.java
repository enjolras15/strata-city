package city.strata;

import java.util.Arrays;

/** Exercises the finished columns, including geometry that can overwrite an earlier pass. */
public final class CityAccessCheck {
    private static final int OFFSET = 64;
    private static final int HEIGHT = 1600;
    private static final int[] DECKS = {112, 272, 432, 592, 752, 912, 1072, 1232, 1392};

    public static void main(String[] args) {
        for (long seed : new long[]{0, 37, -813, Long.MAX_VALUE}) {
            for (int center : new int[]{-512, 0, 768}) {
                checkTower(seed, center, -center);
            }
            checkCoast(seed);
        }
        ServiceAccessCheck.run();
        DrawerCourtCheck.run();
        PlateCityCheck.run();
        ContinentalCityCheck.run();
        OldQuarterCheck.run();
        TowerJourneyCheck.run();
        SnowmeltCheck.run();
        JourneyCheck.run();
        LayerRoomsCheck.run();
        RoadsideCheck.run();
        ScriptLanguageCheck.run();
    }

    private static void checkTower(long seed, int x, int z) {
        Material[] shaft = column(seed, x, z);
        Material[] backing = column(seed, x, z - 1);
        for (int y = 9; y <= 1401; y++) {
            require(shaft[y + OFFSET] == Material.LADDER_SOUTH, "ladder", seed, x, y, z);
            require(backing[y + OFFSET] != Material.AIR, "ladder backing", seed, x, y, z - 1);
        }
        for (int step = 1; step <= 26; step++) {
            Material[] exit = column(seed, x, z + step);
            checkLanding(exit, 8, seed, x, z + step);
            for (int deck : DECKS) {
                checkLanding(exit, deck - 24, seed, x, z + step);
                checkLanding(exit, deck, seed, x, z + step);
            }
        }
        require(Arrays.equals(shaft, column(seed, x, z)), "repeat sample", seed, x, 8, z);
    }

    private static void checkLanding(Material[] exit, int y, long seed, int x, int z) {
        require(exit[y + OFFSET] != Material.AIR && exit[y + OFFSET] != Material.WATER,
                "landing", seed, x, y, z);
        require(exit[y + OFFSET + 1] == Material.AIR && exit[y + OFFSET + 2] == Material.AIR,
                "door clearance", seed, x, y, z);
    }

    private static void checkCoast(long seed) {
        Material[] before = new Material[640];
        Material[] after = new Material[HEIGHT];
        for (int z = -167; z < 169; z += 7) {
            for (int x = -173; x < 170; x += 7) {
                Arrays.fill(before, Material.AIR);
                Arrays.fill(after, Material.AIR);
                city.strata.terraces.City.column(seed, x, z, before);
                City.column(seed, x, z, after);
                int mismatch = Arrays.mismatch(before, 0, OFFSET + 46, after, 0, OFFSET + 46);
                require(mismatch < 0, "1.1.0 coast, sea or pier", seed, x, mismatch - OFFSET, z);
            }
        }
    }

    static Material[] column(long seed, int x, int z) {
        Material[] blocks = new Material[HEIGHT];
        Arrays.fill(blocks, Material.AIR);
        City.column(seed, x, z, blocks);
        return blocks;
    }

    static void require(boolean condition, String feature, long seed, int x, int y, int z) {
        if (!condition) {
            throw new AssertionError(feature + " at " + x + ", " + y + ", " + z + " (layout seed " + seed + ")");
        }
    }
}
