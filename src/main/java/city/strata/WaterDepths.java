package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A03 and A02 are separate water systems. Local z increases north, away from the road. */
final class WaterDepths {
    private WaterDepths() {}

    static void draw(Material[] out, long seed, int level, int x, int z, int top) {
        long wear = hash(seed, x >> 2, z >> 2);
        if (level == 1) reservoir(out, seed, x, z, top, wear);
        if (level == 2) generatingHall(out, seed, x, z, top, wear);
    }

    private static void reservoir(Material[] out, long seed, int x, int z, int y, long wear) {
        int a = Math.abs(x);
        // Seal the bed and shore even where an old service gallery passes underneath.
        if (a <= 81 && z >= 17 && z <= 65) fill(out, y - 4, y - 1, CYAN_TERRACOTTA);
        if (z >= 65 || a >= 81 && z >= 18) {
            spillway(out, seed, x, z, y, wear);
            return;
        }
        if (z < 18) {
            if (a == 4) set(out, y, z % 6 == 0 ? SEA_LANTERN : EXPOSED_CUT_COPPER);
            if (z == 17 && a > 10 && (wear & 7) != 0) set(out, y + 1, IRON_BARS);
            return;
        }

        // A worn headland narrows to a ledge level with the water. At its toe
        // the bottom drops by a single block before the deep collecting pool.
        int end = 40 - a * a / 9 - (int) (wear & 3);
        int width = 7 + Math.max(0, 28 - z) + (int) ((wear >>> 4) & 3);
        if (a < width && z <= end) {
            set(out, y, a == width - 1 || z == end ? CRACKED_STONE_BRICKS : SMOOTH_STONE);
            if (x == 3 && z == 34) set(out, y + 1, WATER_CAULDRON);
            if (x == -4 && z == 33) set(out, y + 1, REST_SEAT);
            if (x == -3 && z == 33) set(out, y + 1, SPRUCE_PLANKS);
            return;
        }
        int depth = Math.min(4, 1 + Math.min(z - 18, Math.max(0, Math.max(a - 10, z - 42))));
        set(out, y - depth, (wear & 15) == 0 ? SEA_LANTERN : CYAN_TERRACOTTA);
        fill(out, y - depth + 1, y, WATER);
        if (a >= 14 && a <= 26 && z >= 25 && z <= 41 && (wear & 15) == 1) {
            fill(out, y - depth + 1, y + (int) ((wear >>> 8) & 3), TUFF);
            if ((x + z) % 6 == 0) set(out, y + 1 + (int) ((wear >>> 8) & 3), IRON_BARS);
        }
        // A pair of lattice masts on isolated concrete feet marks the former cable crossing.
        int u = Math.abs(a - 54), v = Math.abs(z - 35);
        if (u <= 6 && v <= 6) {
            fill(out, y - depth + 1, y + 3, STONE_BRICKS);
            fill(out, y + 4, y + 5, POLISHED_BASALT);
            if (u == 3 && v == 3) fill(out, y + 6, y + 46, POLISHED_BASALT);
            if (u == 3 && v <= 3 || v == 3 && u <= 3) {
                for (int h = 6; h <= 39; h += 8) {
                    set(out, y + h, POLISHED_BASALT);
                    int brace = u == 3 ? v : u;
                    fill(out, y + h + 3 + brace, y + h + 4 + brace, IRON_BARS);
                    fill(out, y + h + 3 - brace, y + h + 4 - brace, IRON_BARS);
                }
            }
            if (u <= 4 && v <= 4) set(out, y + 47, WEATHERED_COPPER);
            if (u == 0 && v == 0) {
                fill(out, y + 48, y + 56, IRON_BARS);
                set(out, y + 57, SEA_LANTERN);
            }
        }
        if (z >= 58) mouths(out, seed, x, z, y);
    }

    private static void spillway(Material[] out, long seed, int x, int z, int y, long wear) {
        int bay = Math.floorDiv(x + 16, 32);
        int d = Math.abs(x - bay * 32);
        long span = hash(seed, bay, 97);
        int height = z < 65 ? 14 + (z - 18) : 74 + (int) (span & 15);
        Material skin = (wear & 7) == 0 ? TUFF : LIGHT_GRAY_CONCRETE;
        fill(out, y + 1, y + height, skin);
        fill(out, y + 1, y + 3, POLISHED_BASALT);
        if (z < 65) {
            if (z % 8 < 2) fill(out, y + 1, y + height, CYAN_TERRACOTTA);
            return;
        }
        if (d >= 14) {
            fill(out, y + 1, y + 96, POLISHED_BASALT);
            if (d == 15 && z == 65) fill(out, y + 12, y + 88, WEATHERED_COPPER);
            if (d == 16 && z == 68) fill(out, y + 97, y + 108, IRON_BARS);
        } else {
            for (int h = 49; h < height - 4; h += 9) {
                fill(out, y + h, y + h + 2, d % 6 == 0 ? POLISHED_BASALT : TINTED_GLASS);
                if (z == 65 && d == 1 && (span & 16) == 0) set(out, y + h, SEA_LANTERN);
            }
            fill(out, y + 41, y + 42, WEATHERED_COPPER);
            set(out, y + height + 1, DEEPSLATE_TILES);
            if (z == 65 && d % 7 != 0) set(out, y + height + 2, IRON_BARS);
        }
    }

    private static void mouths(Material[] out, long seed, int x, int z, int y) {
        int bay = Math.floorDiv(x + 16, 32), d = Math.abs(x - bay * 32);
        if (d > 9 || Math.abs(bay) > 2) return;
        long mouth = hash(seed, bay, 66);
        int h = y + 24 + (int) (mouth & 7);
        boolean flowing = Math.abs(bay) <= 1 || (mouth & 8) == 0;
        for (int i = -9; i <= 9; i++) {
            int r = i * i + d * d;
            if (r <= 85 && (z >= 60 || r >= 49))
                set(out, h + i, r < 49 ? POLISHED_BLACKSTONE : z < 60 ? WEATHERED_COPPER : POLISHED_BASALT);
        }
        if (d == 0 && z == 60) set(out, h + 5, SEA_LANTERN);
        // Every elevated source has a solid collar. No water can escape onto a service floor.
        if (flowing && d <= 3 && z >= 59 && z <= 63) {
            if (d == 3 || z == 59 || z == 63) set(out, h - 2, WEATHERED_COPPER);
            else {
                set(out, h - 2, WATER);
                fill(out, y + 1, h - 3, FALLING_WATER);
            }
        }
    }

    private static void generatingHall(Material[] out, long seed, int x, int z, int y, long wear) {
        int a = Math.abs(x);
        if (a > 80 || z > 73) return;
        if (z < 12) {
            if (a >= 5 && (wear & 7) != 0) set(out, y + 1, SNOW);
            return;
        }
        int rib = Math.abs(Math.floorMod(x + 8, 16) - 8);
        int roof = y + 49 + Math.min(14, Math.min(z - 12, 73 - z));
        boolean end = z <= 14 || z >= 71;
        if (end || a >= 78) {
            fill(out, y + 1, roof, rib <= 1 ? POLISHED_BASALT : CYAN_TERRACOTTA);
            if (rib >= 3 && a < 78) fill(out, y + 20, y + 39, TINTED_GLASS);
            if (a <= 5 && z <= 14) {
                fill(out, y + 1, y + 8, AIR);
                set(out, y + 9, a == 4 ? OCHRE_FROGLIGHT : BROWN_TERRACOTTA);
            }
        }
        fill(out, roof, roof + 2, rib < 2 ? POLISHED_BASALT : z % 15 <= 2 ? GLASS : GRAY_CONCRETE);
        if (rib < 2) fill(out, y + 46, roof - 1, DEEPSLATE_TILES);
        if (end || a >= 78) return;
        if (z == 23 && rib == 0) {
            fill(out, y + 14, y + 45, CHAIN);
            set(out, y + 13, OCHRE_FROGLIGHT);
        }
        if (a >= 19 && a <= 76) {
            int machine = (a - 19) / 20;
            int h = 26 + (int) (hash(seed, (1 + machine) * Integer.signum(x), 31) & 15);
            int u = (a - 19) % 20 - 9;
            int r = u * u + (z - 44) * (z - 44);
            if (r <= 81) {
                fill(out, y + 1, y + h, r > 59 ? POLISHED_BASALT : DEEPSLATE_TILES);
                for (int j = 4; j < h; j += 7) set(out, y + j, WEATHERED_COPPER);
                if (r <= 49) fill(out, y + h + 1, y + h + 3, EXPOSED_CUT_COPPER);
                if (r < 12) fill(out, y + h + 4, roof, POLISHED_BASALT);
                if (Math.abs(u) == 4 && z == 37) fill(out, y + 6, y + 11, OCHRE_FROGLIGHT);
            }
        }
        // The generator plinth blocks a direct view of the leak from the entrance.
        if (a <= 8 && z >= 29 && z <= 34) {
            fill(out, y + 1, y + 13, POLISHED_BASALT);
            if (a <= 6) fill(out, y + 14, y + 17, CYAN_TERRACOTTA);
            if (a % 3 == 0) fill(out, y + 5, y + 11, EXPOSED_CUT_COPPER);
        }
        if (a <= 18) {
            if (z <= 24 && x == 0 || z == 24 && x >= 0 && x <= 12 || x == 12 && z >= 24 && z <= 44)
                set(out, y, z % 8 == 0 && x % 4 == 0 ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
            if (z >= 40 && z <= 48 && a <= 7) {
                set(out, y - 1, a == 2 && z == 45 ? OCHRE_FROGLIGHT : DEEPSLATE_TILES);
                set(out, y, a <= 4 && z >= 42 && z <= 46 ? WATER : SPRUCE_PLANKS);
                if (z == 48 && a == 6) set(out, y + 1, REST_SEAT);
            }
        }
        // The header runs across the turbine bank. A broken union above a shallow
        // maintenance recess makes a bath without a purpose-built bathing room.
        int v = Math.abs(z - 44);
        if (v <= 2) {
            fill(out, y + 11, y + 15, a % 10 == 0 ? EXPOSED_CUT_COPPER : POLISHED_BASALT);
            if (a % 10 == 0) fill(out, y + 10, y + 16, EXPOSED_CUT_COPPER);
            if (a + v == 1) fill(out, y + 9, y + 10, OCHRE_FROGLIGHT);
            if (a + v == 0) {
                set(out, y + 9, WATER);
                fill(out, y + 1, y + 8, FALLING_WATER);
            }
        }
        if (z >= 54 && z <= 69 && a <= 72) {
            int d = (z - 54) % 6;
            int h = y + 5 + (z - 54) / 6 * 7;
            if (d < 3) {
                fill(out, h, h + 2, a % 12 == 0 ? WEATHERED_COPPER : POLISHED_BASALT);
                if (a % 24 <= 2) fill(out, y + 1, h - 1, POLISHED_BASALT);
            }
        }
    }
}
