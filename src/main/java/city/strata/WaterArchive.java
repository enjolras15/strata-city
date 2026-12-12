package city.strata;

import static city.strata.City.fill;
import static city.strata.City.set;
import static city.strata.Material.*;

/** The intake, settling ponds and one sealed nursery share a single return line. */
final class WaterArchive {
    private WaterArchive() {}

    static void draw(Material[] out, long seed, int u, int v, int top) {
        int a = Math.abs(v);
        if (u < 36) {
            intake(out, u, a, top);
            return;
        }

        // A ribbed raft spans the light well. The deeper transverse girders sit under
        // each row of basins, with a pair of exposed return pipes below the centre.
        int rib = Math.abs(Math.floorMod(u - 55 + 11, 22) - 11);
        int depth = rib < 2 || a >= 43 || u < 40 || u >= 91 ? 14 : 6;
        fill(out, top - depth, top - 1, GRAY_CONCRETE);
        set(out, top - depth, DEEPSLATE_TILES);
        if (a >= 7 && a <= 11) {
            int r = Math.abs(a - 9) == 2 ? 1 : 2;
            fill(out, top - 16 - r, top - 16 + r, rib < 2 ? POLISHED_BASALT : CYAN_TERRACOTTA);
            if (rib < 2 || u <= 37 || u >= 92) fill(out, top - 14, top - 6, POLISHED_BASALT);
        }
        if (rib < 3 && a >= 33 && a <= 39) {
            fill(out, top - 32, top - 14, POLISHED_BASALT);
            fill(out, top - 18, top - 14, DEEPSLATE_TILES);
        }
        set(out, top, a % 9 == 0 || u % 11 == 0 ? SMOOTH_STONE : POLISHED_ANDESITE);
        ceiling(out, seed, u, v, top);
        if (u < 44) {
            // A sealed bulkhead forces a turn after parking. Light spills out of
            // the inspection hatch to the right before the nursery is visible.
            fill(out, top + 1, top + 30, u == 36 && a <= 4 ? POLISHED_BLACKSTONE : GRAY_CONCRETE);
            if (u == 36 && a <= 4)
                for (int y = 2; y <= 12; y += 3) set(out, top + y, DEEPSLATE_TILES);
            if (v >= 7 && v <= 11) {
                boolean jamb = v == 7 || v == 11;
                fill(out, top + 1, top + 4, jamb ? POLISHED_BASALT : AIR);
                set(out, top + 5, !jamb && (u == 36 || u == 42) ? SEA_LANTERN : WEATHERED_COPPER);
                if (!jamb && v != 9) set(out, top, WEATHERED_COPPER);
            }
            return;
        }
        if (a >= 45 || u >= 93) {
            fill(out, top + 1, top + 30, LIGHT_GRAY_CONCRETE);
            fill(out, top + 1, top + 3, CYAN_TERRACOTTA);
            fill(out, top + 27, top + 29, POLISHED_BASALT);
            if (rib < 2 || u >= 93 && a % 18 == 0) fill(out, top + 1, top + 30, GRAY_CONCRETE);
            return;
        }
        settlingPonds(out, seed, u, v, top);
        recoveryGantry(out, seed, u, v, top);
        nursery(out, u, a, top);
    }

    // A carriage on twin ceiling rails was left halfway through lifting a filter.
    // The mesh hangs over a single settling pond. The centre aisle stays empty.
    private static void recoveryGantry(Material[] out, long seed, int u, int v, int top) {
        int x = u - 77, a = Math.abs(x);
        if (a > 11) return;
        if (a == 7) {
            fill(out, top + 24, top + 25, DEEPSLATE_TILES);
            if (Math.floorMod(v, 9) == 0) fill(out, top + 25, top + 29, POLISHED_BASALT);
        }
        int z = Math.abs(v - ((seed & 1) == 0 ? 16 : 34));
        if (z > 7) return;
        if (a <= 8 && z <= 3) {
            fill(out, top + 21, top + 23, a <= 4 ? CYAN_TERRACOTTA : POLISHED_BASALT);
            if (z == 3 && a <= 3) {
                set(out, top + 22, a == 0 ? SEA_LANTERN : POLISHED_BLACKSTONE);
                set(out, top + 23, WEATHERED_COPPER);
            }
            if (a < 3) fill(out, top + 19, top + 20, DEEPSLATE_TILES);
        }
        int lift = 5 + (int) ((seed >>> 3) & 3);
        if (z == 2 && a >= 2 && a <= 6) {
            int elbow = top + 20 - (a - 2) * 2;
            fill(out, elbow - 2, elbow, a == 6 || a == 2 ? POLISHED_BLACKSTONE : IRON_BLOCK);
            if (a == 6) fill(out, top + lift + 1, elbow - 2, CHAIN);
        }
        if (a <= 6 && z <= 4 && (a == 6 || z == 4 || a % 3 == 0)) {
            set(out, top + lift, a == 6 || z == 4 ? POLISHED_BASALT : IRON_BARS);
        }
    }

    /** Three pairs of enormous intake grilles flank the narrow, sparsely lit bridge. */
    private static void intake(Material[] out, int u, int a, int top) {
        if (a > 30) return;
        int offset = Math.floorMod(u - 1, 10) - 5;
        if (a >= 28) {
            fill(out, top - 20, top + 25, Math.abs(offset) == 5 ? POLISHED_BASALT : GRAY_CONCRETE);
            return;
        }
        if (a >= 17 && a <= 19 && u >= 2) {
            fill(out, top - 14, top - 12, offset == 0 ? POLISHED_BASALT : CYAN_TERRACOTTA);
        }
        fill(out, top + 20, top + 22, DEEPSLATE_TILES);
        if (offset == 0) fill(out, top + 18, top + 19, POLISHED_BASALT);
        if (a > 6 && u > 0 && u < 31 && Math.abs(offset) < 5) {
            // The cross grille is recessed a block behind the rolled lip.
            for (int y = -4; y <= 4; y++) {
                int d = y * y + offset * offset;
                if (d >= 13 && d <= 20) {
                    set(out, top + 4 + y, a == 7 || a % 9 == 0 ? CYAN_TERRACOTTA : POLISHED_BASALT);
                } else if (d < 13 && a == 8 && (offset == 0 || y == 0)) {
                    set(out, top + 4 + y, IRON_BARS);
                }
            }
            if (a == 18 && Math.abs(offset) <= 2) {
                if (Math.abs(offset) == 2) fill(out, top + 9, top + 19, CHAIN);
                fill(out, top - 12, top, POLISHED_BASALT);
            }
        }
        int width = u < 26 ? 4 : 14;
        if (a > width) return;
        fill(out, top - 2, top - 1, GRAY_CONCRETE);
        set(out, top, u % 10 == 0 ? SMOOTH_STONE : POLISHED_ANDESITE);
        if (offset == 0 && a <= 2) fill(out, top - 24, top - 3, POLISHED_BASALT);
        if (a == width) {
            set(out, top + 1, IRON_BARS);
            if (u == 4 || u == 19 || u == 33) {
                fill(out, top + 1, top + 4, POLISHED_BASALT);
                set(out, top + 5, OCHRE_FROGLIGHT);
                set(out, top + 6, SMOOTH_STONE_SLAB);
            }
        }
        if (u == 26 || u == 34) {
            if (a == 4) set(out, top, WEATHERED_COPPER);
            if (a == 5) set(out, top, SEA_LANTERN);
        }
        if (u == 35 && a > 4 && a < 7) fill(out, top + 1, top + 12, POLISHED_BASALT);
    }

    private static void ceiling(Material[] out, long seed, int u, int v, int top) {
        int a = Math.abs(v);
        fill(out, top + 30, top + 32, GRAY_CONCRETE);
        if ((u - 43) % 12 == 0 || a % 18 == 0) {
            fill(out, top + 28, top + 29, POLISHED_BASALT);
        } else if ((u - 43) % 4 == 2 && (a % 6 == 3 || a % 6 == 2)) {
            boolean live = a <= 9 || (City.hash(seed, u / 12, Math.floorDiv(v, 18)) & 3) != 0;
            set(out, top + 30, live ? SEA_LANTERN : TINTED_GLASS);
        }

        // Paired pressure vessels can be read from the other side of the well.
        int dx = u - 67, dz = a - 26;
        int r2 = dx * dx + dz * dz;
        int cap = 54 + (int) (City.hash(seed, 67, Integer.signum(v)) & 15);
        if (r2 <= 110) {
            if (r2 >= 88) fill(out, top + 33, top + cap, CYAN_TERRACOTTA);
            for (int y = 34; y < cap; y += 8) set(out, top + y, POLISHED_BASALT);
            fill(out, top + cap, top + cap + 1, GRAY_CONCRETE);
            if (r2 <= 69) set(out, top + cap + 2, LIGHT_GRAY_CONCRETE);
            if (r2 <= 10) fill(out, top + cap + 3, top + cap + 5, POLISHED_BASALT);
        }
        if (dx == -11 && Math.abs(dz) <= 1) {
            fill(out, top + 33, top + cap, WEATHERED_COPPER);
            for (int y = 34; y < cap; y += 8) set(out, top + y, IRON_BLOCK);
        }
        if (a <= 18 && Math.abs(dx) <= 2) {
            int height = Math.abs(dx) == 2 ? 1 : 2;
            fill(out, top + 43 - height, top + 43 + height,
                a % 8 == 0 ? DEEPSLATE_TILES : WEATHERED_COPPER);
        }
    }

    private static void settlingPonds(Material[] out, long seed, int u, int v, int top) {
        int a = Math.abs(v);
        int pond = u < 66 ? 55 : 77;
        int row = a < 25 ? 16 : 34;
        int x = Math.abs(u - pond), z = Math.abs(a - row);
        if (x <= 9 && z <= 7) {
            boolean dry = (City.hash(seed, pond, row * Integer.signum(v)) & 3) == 0;
            if (x == 9 || z == 7) {
                set(out, top, dry ? TUFF : SMOOTH_STONE);
            } else {
                set(out, top, dry ? AIR : WATER);
                set(out, top - 1, dry ? CRACKED_STONE_BRICKS : CYAN_TERRACOTTA);
                if (!dry && x == 6 && z == 5) set(out, top - 1, SEA_LANTERN);
            }
        }
        if (a == 6 && (u == 48 || u == 59 || u == 71)) set(out, top, SEA_LANTERN);
        if (u >= 88 && u <= 91 && (a == 16 || a == 34)) {
            fill(out, top + 1, top + 2, POLISHED_BASALT);
            if (u == 89) set(out, top + 2, WEATHERED_COPPER);
        }
        if (u == 92 && (a == 16 || a == 34)) fill(out, top + 1, top + 29, POLISHED_BASALT);
    }

    private static void nursery(Material[] out, int u, int a, int top) {
        int x = Math.abs(u - 65);
        if (x <= 4 && a <= 4) {
            boolean wall = x == 4 || a == 4;
            boolean corner = x == 4 && a == 4;
            // A standing traveller's eyes are 2.62 blocks above the pavement datum.
            // The horizontal seal belongs above that sightline, never across it.
            set(out, top, x + a == 0 ? LIFE_PUMP : x == 3 && a == 3 ? SEA_LANTERN : CYAN_TERRACOTTA);
            set(out, top + 1, corner ? WEATHERED_COPPER : wall ? VIEW_LOWER : WATER);
            set(out, top + 2, corner ? WEATHERED_COPPER : wall ? VIEW_UPPER : WATER);
            set(out, top + 3, corner ? SMOOTH_STONE : GLASS);
            if (u == 61 && a == 0) set(out, top + 1, FEED_CHUTE);
        }
        // Both mains return from the back wall to the only illuminated tank at eye level.
        if (u >= 70 && u <= 88 && a == 3) {
            set(out, top + 1, u % 6 == 0 ? WEATHERED_COPPER : POLISHED_BASALT);
        }
        int dx = u - 89, dz = a - 3;
        if (dx * dx + dz * dz <= 4) {
            fill(out, top + 1, top + 30, CYAN_TERRACOTTA);
            for (int y = 2; y < 30; y += 7) set(out, top + y, POLISHED_BASALT);
            if (dx == -2) fill(out, top + 4, top + 7, SEA_LANTERN);
        }
    }
}
