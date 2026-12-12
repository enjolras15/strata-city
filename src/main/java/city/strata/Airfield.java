package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A strip of unused pavement, a gantry large enough to build an aircraft,
 * and the much smaller room where its last builder slept. The hangar opens east. */
final class Airfield {
    private Airfield() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        if (Math.abs(z) <= 5) return;
        long wear = hash(seed, x >> 2, z >> 2);
        if (z < 0) {
            beacon(out, seed, x + 62, z + 29, top);
            if (z < -9 && (wear & 15) < 11 && Math.abs(x + 62) > 12) set(out, top + 1, SNOW);
            return;
        }
        if (x >= 8) strip(out, seed, x, z - 35, top, wear);
        if (Math.abs(x) < 6 && z < 17) {
            set(out, top, Math.abs(x) == 4 ? WHITE_TERRACOTTA : SMOOTH_STONE);
            if (Math.abs(x) == 5 && z == 9) {
                fill(out, top + 1, top + 2, POLISHED_BASALT);
                set(out, top + 3, OCHRE_FROGLIGHT);
            }
        }
        if (x < -77 || x > 7 || z < 12 || z > 58) return;
        shell(out, x, z, top, wear);
        if (x >= -49 && x <= -15 && z >= 20 && z <= 48) glider(out, x + 32, z - 34, top);
        if (x >= -55 && x <= -40 && z >= 46 && z <= 56) cabin(out, x, z, top);
    }

    private static void shell(Material[] out, int x, int z, int top, long wear) {
        int a = Math.abs(z - 35);
        int roof = top + 34 - a * a / 50;
        int bay = Math.floorMod(x + 76, 10);
        boolean rib = bay < 2;
        boolean end = x == -77 || x == 7;
        Material skin = (wear & 7) == 0 ? TUFF : GRAY_CONCRETE;
        set(out, top, bay == 0 || a % 9 == 0 ? STONE_BRICKS : LIGHT_GRAY_CONCRETE);
        if (a == 23 || end) {
            fill(out, top + 1, roof, rib || end ? POLISHED_BASALT : skin);
            if (x == 7 && a <= 15) {
                fill(out, top + 1, top + 14, AIR);
                fill(out, top + 15, top + 17, DEEPSLATE_TILES);
                set(out, top + 18, EXPOSED_CUT_COPPER);
            }
            if (a == 23 && !rib && !end) {
                fill(out, top + 13, top + 16, (wear & 3) == 0 ? TINTED_GLASS : GLASS);
                if (bay == 6) fill(out, top + 13, top + 16, POLISHED_BASALT);
            }
            if (z == 12 && Math.abs(x) <= 3) {
                fill(out, top + 1, top + 6, AIR);
                set(out, top + 7, Math.abs(x) <= 1 ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
            }
        }
        fill(out, roof - 1, roof, rib ? DEEPSLATE_TILES : skin);
        if (a <= 2 && !rib && !end) fill(out, roof - 1, roof, GLASS);
        if (rib) {
            // Sawtooth web between the arch and the level tie across each span.
            int low = top + 19;
            fill(out, low, low + 1, POLISHED_BASALT);
            int rise = Math.abs(Math.floorMod(z, 10) - 5) * 2;
            fill(out, low + rise, low + rise + 2, WEATHERED_COPPER);
            if (a >= 21) fill(out, top + 1, roof, POLISHED_BASALT);
            if (a % 10 == 0) fill(out, low + 2, roof - 1, POLISHED_BASALT);
            if (a == 10 && bay == 0) {
                fill(out, top + 13, low - 1, CHAIN);
                set(out, top + 12, (wear & 7) == 0 ? IRON_BLOCK : OCHRE_FROGLIGHT);
            }
        }
        // The old loading bay is shuttered, with a person-sized way through to the west.
        if (x >= -15 && x <= 6 && z >= 13 && z <= 19) {
            fill(out, top + 7, top + 8, DEEPSLATE_TILES);
            if (z == 19 || x == -15 || x == 6) {
                fill(out, top + 1, top + 6, CYAN_TERRACOTTA);
                if (z == 19 && x == -8) fill(out, top + 1, top + 3, AIR);
                if (z == 19 && Math.abs(x + 8) <= 1) set(out, top + 4, OCHRE_FROGLIGHT);
            }
        }
        if (z == 16 && x >= -8 && x <= 0 || x == -8 && z >= 16 && z <= 49
                || z == 49 && x >= -40 && x <= -8)
            set(out, top, (wear & 7) == 0 ? CRACKED_STONE_BRICKS : EXPOSED_CUT_COPPER);
        if (x == -8 && (z == 16 || z == 49)) set(out, top, OCHRE_FROGLIGHT);
    }

    private static void cabin(Material[] out, int x, int z, int top) {
        set(out, top, SPRUCE_PLANKS);
        set(out, top + 6, DEEPSLATE_TILES);
        if (x == -55 || x == -40 || z == 46 || z == 56) {
            fill(out, top + 1, top + 5, BROWN_TERRACOTTA);
            if (x == -40 && z == 49) {
                fill(out, top + 1, top + 3, AIR);
                set(out, top + 4, OCHRE_FROGLIGHT);
            }
            if (z == 46 && x >= -52 && x <= -44) fill(out, top + 2, top + 3, GLASS);
            return;
        }
        // A paper-covered desk, one narrow bunk and a chair looking back into the hall.
        if (x >= -51 && x <= -45 && z == 51) {
            set(out, top + 1, x == -48 ? SIGNAL_FIELD : SPRUCE_PLANKS);
            if (x == -50 || x == -46) set(out, top + 2, SMOOTH_STONE_SLAB);
        }
        if (x == -53 && z == 53) set(out, top + 1, REST_SEAT);
        if (x == -42 && z >= 51 && z <= 54) {
            set(out, top + 1, z == 54 ? WHITE_TERRACOTTA : CYAN_TERRACOTTA);
            if (z == 51 || z == 54) set(out, top + 2, IRON_BARS);
        }
        if (x == -52 && z == 49) {
            set(out, top + 5, CHAIN);
            set(out, top + 4, OCHRE_FROGLIGHT);
        }
    }

    private static void glider(Material[] out, int x, int z, int top) {
        int a = Math.abs(z);
        // The body tapers to an open tail. The two trestles still carry the spar.
        if (z == 0 && x >= -15 && x <= 13) {
            fill(out, top + 4, top + (x < -5 ? 5 : 6), x < -6 ? SPRUCE_PLANKS : WHITE_TERRACOTTA);
            if (x >= -14 && x <= -10) fill(out, top + 6, top + 10 - (x + 14) / 2, CYAN_TERRACOTTA);
            if (x >= 4 && x <= 7) set(out, top + 7, TINTED_GLASS);
            if (x == 13) fill(out, top + 4, top + 6, EXPOSED_CUT_COPPER);
        }
        if (a <= 4 && x >= -14 && x <= -12) set(out, top + 6, WHITE_TERRACOTTA);
        if (a <= 1 && x >= -4 && x <= 11) fill(out, top + 4, top + 5, CYAN_TERRACOTTA);
        if ((x == -3 || x == 7) && a == 1) fill(out, top + 1, top + 3, POLISHED_BASALT);
        if (x == 0 && a == 9) fill(out, top + 1, top + 6, SPRUCE_PLANKS);
        if (x == 0 && (a == 8 || a == 10)) set(out, top + 1, SPRUCE_PLANKS);
        if (a <= 14 && x >= -3 + a / 7 && x <= 3) {
            // Fabric survives on the near wing. On the far side only the frame remains.
            if (x == 0 || x == 3 || a % 3 == 0) set(out, top + 7, SPRUCE_PLANKS);
            else if (z <= 4 || a == 14) set(out, top + 7, WHITE_TERRACOTTA);
            if (a < 12 && x == 1 && z <= 4) set(out, top + 8, SMOOTH_STONE_SLAB);
        }
    }

    private static void strip(Material[] out, long seed, int x, int z, int top, long wear) {
        int a = Math.abs(z);
        if (a < 16) {
            int split = 42 + (int) (hash(seed, 6, 1) & 31) + z / 2 + (int) (wear & 3);
            Material floor = x % 12 == 0 || a % 8 == 0 ? STONE_BRICKS : SMOOTH_STONE;
            if (a == 14 || a == 0 && x % 14 <= 6 || x > 102 && x < 116 && a % 4 <= 1)
                floor = WHITE_TERRACOTTA;
            if (Math.abs(x - split) <= 1) floor = x == split ? POLISHED_BLACKSTONE : CRACKED_STONE_BRICKS;
            set(out, top, floor);
        } else if (a == 17 && x % 12 == 8) {
            set(out, top + 1, x > 100 ? OCHRE_FROGLIGHT : SEA_LANTERN);
        } else if (a == 23 && x % 24 == 8) {
            int h = 10 + (int) (wear & 15);
            fill(out, top + 1, top + h, IRON_BARS);
            set(out, top + h + 1, EXPOSED_CUT_COPPER);
        } else if (a > 17 && (wear & 15) < 7) set(out, top + 1, SNOW);
    }

    private static void beacon(Material[] out, long seed, int x, int z, int top) {
        int r = Math.max(Math.abs(x), Math.abs(z));
        if (r > 12) return;
        int cabin = top + 48 + (int) (hash(seed, 14, 3) & 7);
        if (r <= 6) fill(out, top + 1, cabin, r == 6 ? POLISHED_BASALT : GRAY_CONCRETE);
        if (r > 6 && r < 10) fill(out, cabin - (10 - r) * 2, cabin, POLISHED_BASALT);
        fill(out, cabin, cabin + 1, WEATHERED_COPPER);
        if (r == 12) set(out, cabin + 2, IRON_BARS);
        if (r <= 10) {
            if (r == 9) fill(out, cabin + 2, cabin + 7, x % 5 == 0 || z % 5 == 0 ? POLISHED_BASALT : GLASS);
            fill(out, cabin + 8, cabin + 9, DEEPSLATE_TILES);
        }
        if (r <= 2) fill(out, cabin + 2, cabin + 7, OCHRE_FROGLIGHT);
        if (r == 0) {
            fill(out, cabin + 10, cabin + 28, IRON_BARS);
            set(out, cabin + 29, OCHRE_FROGLIGHT);
        }
    }
}
