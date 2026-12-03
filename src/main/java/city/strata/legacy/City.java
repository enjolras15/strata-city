package city.strata.legacy;

import java.util.Arrays;
import city.strata.Material;
import static city.strata.Material.*;

/** The city is sampled in world coordinates, independent of chunk boundaries and generation order. */
public final class City {
    private static final int MIN_Y = -64;
    private static final int SEA = 2;
    private static final int[] DECKS = {80, 164, 248};
    private static final int FOUNDATION_DEPTH = 14;
    private static final ThreadLocal<District> LAST_DISTRICT = new ThreadLocal<>();

    private City() {}

    /** The caller supplies an air-filled array spanning Y=-64 through 319. */
    public static void column(long seed, int x, int z, Material[] out) {
        int dx = (x + 128 & 255) - 128;
        int dz = (z + 128 & 255) - 128;
        int cx = x - dx;
        int cz = z - dz;
        District district = LAST_DISTRICT.get();
        if (district == null || district.seed != seed || district.x != cx || district.z != cz) {
            district = new District(seed, cx, cz);
            LAST_DISTRICT.set(district);
        }
        int surface = ground(seed, x, z, dx, dz, out);
        for (int i = 0; i < DECKS.length; i++) {
            int floor = DECKS[i];
            Plate plate = district.plates[i];
            int margin = plate.margin(dx, dz);
            if (margin >= 0) {
                foundation(out, x, z, dx, dz, floor, margin);
                if (plate.supportsPlot(dx, dz)) {
                    Skyline.decorate(seed, x, z, i + 1, floor, out);
                }
            } else {
                bridge(out, dx, dz, floor);
            }
        }
        auxiliaryPiers(out, dx, dz, surface, district);
        mainPier(out, dx, dz, surface);
        roofStair(out, dx, dz);
    }

    private static int ground(long seed, int x, int z, int dx, int dz, Material[] out) {
        double relief = terrainNoise(seed, x, z, 128) * 27
                + terrainNoise(seed ^ 0x345826dL, x, z, 32) * 4;
        // Each service tower stands on a dry apron with a continuous graded approach.
        double apron = Math.min(1, Math.max(0, (Math.max(Math.abs(dx), Math.abs(dz)) - 20) / 28.0));
        int top = (int) Math.round(8 + (relief - 6) * apron);
        set(out, -64, BEDROCK);
        fill(out, -63, Math.min(top - 3, -30), DEEPSLATE);
        fill(out, -29, top - 3, STONE);
        long detail = hash(seed, x, z);
        if ((detail & 3) == 0) {
            int oreY = -56 + (int) (detail >>> 22 & 31);
            if (oreY < top - 3) set(out, oreY, (detail & 8) == 0 ? IRON_ORE : COPPER_ORE);
        }
        if ((detail & 7) == 1 && top > -18) set(out, -18 + (int) (detail >>> 16 & 7), COAL_ORE);
        Material surface = top <= SEA + 2 ? SAND : GRAVEL;
        if (Math.abs(dx) < 15 && Math.abs(dz) < 16) surface = (x & 7) == 0 ? POLISHED_ANDESITE : SMOOTH_STONE;
        fill(out, top - 2, top - 1, TUFF);
        set(out, top, surface);
        fill(out, top + 1, SEA, WATER);
        return top;
    }

    private static void foundation(Material[] out, int x, int z, int dx, int dz, int floor, int margin) {
        int base = floor - FOUNDATION_DEPTH;
        int px = x & 31;
        int pz = z & 31;
        int roadDistance = Math.min(axisDistance(px), axisDistance(pz));
        // Ribs, a stepped fascia, and gaps between ribs make the underside legible from far below.
        if (margin >= 3 && (px <= 1 || pz <= 1)) fill(out, base - 3, base - 1, DEEPSLATE_TILES);
        if (margin >= 2) set(out, base - 1, GRAY_CONCRETE);
        set(out, base, POLISHED_ANDESITE);
        set(out, base + 1, roadDistance == 0 ? DEEPSLATE_TILES : STONE_BRICKS);
        if (margin <= 1) {
            // Slotted ventilation galleries around the free edges of the slab.
            boolean post = ((dx + dz) & 7) <= 1;
            for (int y = base + 2; y <= floor - 2; y++) {
                boolean slot = y >= base + 4 && y <= base + 8 && !post;
                if (!slot) set(out, y, y == base + 3 ? WEATHERED_COPPER : GRAY_CONCRETE);
                else if (((dx + dz) & 3) == 0) set(out, y, IRON_BARS);
            }
        } else if (roadDistance >= 4 && (px == 7 || pz == 7)) {
            // Cross aisles at the district axes remain open. Doorways connect each machinery bay.
            boolean door = px == 7 && pz >= 13 && pz <= 16 || pz == 7 && px >= 13 && px <= 16;
            fill(out, door ? base + 6 : base + 2, floor - 2, STONE_BRICKS);
        } else if (px >= 19 && px <= 22 && pz >= 18 && pz <= 25 && margin >= 5) {
            fill(out, base + 2, base + 5, CYAN_TERRACOTTA);
            set(out, base + 6, WEATHERED_COPPER);
            if (px == 20 && pz == 18) fill(out, base + 7, floor - 2, WEATHERED_COPPER);
        }
        // Utility mains hang overhead, preserving standing clearance.
        if (px == 3 || pz == 3) set(out, floor - 3, WEATHERED_COPPER);
        set(out, floor - 1, roadDistance < 3 && ((x + z) & 7) == 0 ? SEA_LANTERN : GRAY_CONCRETE);
        Material pavement = roadDistance <= 3 ? POLISHED_ANDESITE : LIGHT_GRAY_CONCRETE;
        if (margin == 0 || roadDistance == 4) pavement = STONE_BRICKS;
        if (roadDistance == 0 && ((x + z) & 7) <= 2) pavement = SMOOTH_STONE;
        set(out, floor, pavement);
    }

    private static int axisDistance(int local) {
        return Math.min(local, 32 - local);
    }

    private static void bridge(Material[] out, int dx, int dz, int floor) {
        int across = Math.min(Math.abs(dx), Math.abs(dz));
        if (across > 6) return;
        int along = Math.abs(dx) > Math.abs(dz) ? dx : dz;
        int bay = along & 15;
        if (across < 5) {
            set(out, floor, across == 0 && (along & 7) < 3 ? SMOOTH_STONE : POLISHED_ANDESITE);
            set(out, floor - 1, DEEPSLATE_TILES);
            if (across == 3 || bay <= 1) set(out, floor - 2, GRAY_CONCRETE);
        }
        if (across == 5) {
            fill(out, floor - 1, floor, STONE_BRICKS);
            set(out, floor + 1, IRON_BARS);
            set(out, floor - 5, GRAY_CONCRETE);
            set(out, floor - 5 + Math.min(bay, 16 - bay) / 2, WEATHERED_COPPER);
            if (bay == 0) fill(out, floor - 5, floor + 1, GRAY_CONCRETE);
            if ((along & 31) == 0) set(out, floor + 2, SEA_LANTERN);
        }
        if (across == 6) set(out, floor - 3, WEATHERED_COPPER);
    }

    private static void auxiliaryPiers(Material[] out, int dx, int dz, int surface, District district) {
        int cx = dx < 0 ? -64 : 64;
        int cz = dz < 0 ? -64 : 64;
        int ax = dx - cx;
        int az = dz - cz;
        int r2 = ax * ax + az * az;
        if (r2 > 121) return;
        // Continuous columns under offset upper plates, including where lower plates end earlier.
        int lower = surface;
        for (int i = 0; i < DECKS.length; i++) {
            if (district.plates[i].margin(cx, cz) < 9) continue;
            int ceiling = DECKS[i] - FOUNDATION_DEPTH;
            if (r2 <= 36) {
                fill(out, lower + 1, ceiling - 1, ax == 0 || az == 0 ? POLISHED_ANDESITE : LIGHT_GRAY_CONCRETE);
                for (int y = lower + 10; y < ceiling - 4; y += 17) set(out, y, STONE_BRICKS);
            } else if (ax == 7 && Math.abs(az) <= 1) {
                fill(out, lower + 1, ceiling - 1, WEATHERED_COPPER);
            }
            for (int d = 1; d <= 5; d++) {
                int radius = 12 - d;
                if (r2 <= radius * radius) set(out, ceiling - d, GRAY_CONCRETE);
            }
            lower = DECKS[i];
        }
    }

    private static void mainPier(Material[] out, int dx, int dz, int ground) {
        int r2 = dx * dx + dz * dz;
        if (r2 > 225) return;
        int summit = DECKS[DECKS.length - 1];
        // Outside supply riser, with periodic brackets into the tower shell.
        if (dx >= 11 && dx <= 13 && dz >= 3 && dz <= 5) {
            fill(out, ground + 1, summit + 5, WEATHERED_COPPER);
        }
        if (r2 > 100) {
            for (int floor : DECKS) {
                for (int d = 1; d <= 5; d++) {
                    int radius = 16 - d;
                    if (r2 <= radius * radius) set(out, floor - FOUNDATION_DEPTH - d, GRAY_CONCRETE);
                }
            }
            if (dx == 10 && dz == 4) {
                for (int y = ground + 7; y < summit; y += 12) set(out, y, POLISHED_ANDESITE);
            }
            return;
        }
        boolean skin = r2 >= 64;
        boolean door = Math.abs(dx) <= 2 && dz >= 0;
        for (int y = ground + 1; y <= summit + 7; y++) {
            int offset = y - DECKS[0];
            int band = Math.floorMod(offset, 84);
            boolean landing = y <= summit && (band == 0 || y >= DECKS[0] - FOUNDATION_DEPTH && band == 71);
            boolean entrance = y <= ground + 5 || band >= 1 && band <= 5 && offset > 0
                    || band >= 72 && band <= 76 && y > DECKS[0] - FOUNDATION_DEPTH;
            Material material = AIR;
            if (skin && !(door && entrance)) {
                material = (y & 15) == 0 ? POLISHED_ANDESITE : LIGHT_GRAY_CONCRETE;
                if (dz < 0 && Math.abs(dx) < 3 && (y & 15) >= 5 && (y & 15) <= 11) material = IRON_BARS;
            } else if (landing || y == summit + 7) {
                material = SMOOTH_STONE;
            }
            if (dx == 0 && dz == -1) material = (y & 7) == 0 ? SEA_LANTERN : STONE_BRICKS;
            if (dx == 0 && dz == 0) material = LADDER_SOUTH;
            set(out, y, material);
        }
    }

    /** North entrance to the roof hatch, reached directly from the highest deck's avenue. */
    private static void roofStair(Material[] out, int dx, int dz) {
        if (Math.abs(dx) > 2 || dz < -16 || dz > -10) return;
        int floor = DECKS[DECKS.length - 1];
        int tread = floor + 17 + dz;
        if (Math.abs(dx) == 2) {
            if (dz == -13 || dz == -10) fill(out, floor + 1, tread - 1, POLISHED_ANDESITE);
            set(out, tread, STONE_BRICKS);
            set(out, tread + 1, IRON_BARS);
        } else {
            set(out, tread - 1, GRAY_CONCRETE);
            set(out, tread, STONE_BRICK_STAIRS_SOUTH);
            fill(out, tread + 1, tread + 3, AIR);
        }
    }

    private static void fill(Material[] out, int from, int to, Material material) {
        if (to >= from) Arrays.fill(out, from - MIN_Y, to - MIN_Y + 1, material);
    }

    private static void set(Material[] out, int y, Material material) {
        out[y - MIN_Y] = material;
    }

    private static double terrainNoise(long seed, int x, int z, int scale) {
        int gx = Math.floorDiv(x, scale);
        int gz = Math.floorDiv(z, scale);
        double tx = Math.floorMod(x, scale) / (double) scale;
        double tz = Math.floorMod(z, scale) / (double) scale;
        tx *= tx * (3 - 2 * tx);
        tz *= tz * (3 - 2 * tz);
        double low = lerp(sample(seed, gx, gz), sample(seed, gx + 1, gz), tx);
        double high = lerp(sample(seed, gx, gz + 1), sample(seed, gx + 1, gz + 1), tx);
        return lerp(low, high, tz);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double sample(long seed, int x, int z) {
        return (hash(seed, x, z) >>> 11) * 0x1.0p-52 - 1;
    }

    private static long hash(long seed, int x, int z) {
        long bits = seed ^ x * 0x632be59bd9b4e019L ^ z * 0x9e3779b97f4a7c15L;
        bits = (bits ^ bits >>> 30) * 0xbf58476d1ce4e5b9L;
        bits = (bits ^ bits >>> 27) * 0x94d049bb133111ebL;
        return bits ^ bits >>> 31;
    }

    private static final class District {
        final long seed;
        final int x, z;
        final Plate[] plates = new Plate[DECKS.length];

        District(long seed, int x, int z) {
            this.seed = seed;
            this.x = x;
            this.z = z;
            for (int i = 0; i < plates.length; i++) {
                long bits = hash(seed + 0xdabbad00L * (i + 1), x, z);
                plates[i] = new Plate(bits, i);
            }
        }
    }

    /** Asymmetric octagonal plates, successively recessed to expose lower streets. */
    private static final class Plate {
        final int west, east, north, south, bevel;
        final boolean[] plots = new boolean[64];

        Plate(long bits, int level) {
            int reach = 103 - level * 15;
            west = reach + (int) (bits & 15);
            east = reach + (int) (bits >>> 4 & 15);
            north = reach + (int) (bits >>> 8 & 15);
            south = reach + (int) (bits >>> 12 & 15);
            bevel = 18 + (int) (bits >>> 16 & 31);
            for (int z = -128; z < 128; z += 32) {
                for (int x = -128; x < 128; x += 32) {
                    plots[plotIndex(x, z)] = margin(x + 5, z + 5) >= 1 && margin(x + 26, z + 5) >= 1
                            && margin(x + 5, z + 26) >= 1 && margin(x + 26, z + 26) >= 1;
                }
            }
        }

        int margin(int x, int z) {
            int mx = Math.min(west + x, east - x);
            int mz = Math.min(north + z, south - z);
            return Math.min(Math.min(mx, mz), mx + mz - bevel);
        }

        boolean supportsPlot(int x, int z) {
            return plots[plotIndex(x, z)];
        }

        private static int plotIndex(int x, int z) {
            return ((x + 128) >> 5) + (((z + 128) >> 5) << 3);
        }
    }
}
