package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A06 / A13. A roadside mask recurs at the bend, then at the scale of the hall. */
final class LampTemple {
    private LampTemple() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        int a = Math.abs(x);
        if (Math.abs(z) <= 5) return;
        if (z < 0 || a > 56) {
            memorialRows(out, seed, x, z, top);
            return;
        }

        int bay = Math.abs(a % 12 - 6);
        Material stone = (hash(seed, x, z) & 7) == 0 ? CRACKED_STONE_BRICKS : STONE_BRICKS;
        if (z >= 17) {
            // Deep eaves, an inner ring of beams and a raised central roof.
            int roof = a <= 24 ? 51 : 43;
            int soffit = a < 23 && z > 20 && z < 62 ? roof : 42;
            fill(out, top + soffit, top + roof + 2, DEEPSLATE_TILES);
            if (z <= 20 || z >= 62 || a >= 54) {
                fill(out, top + 1, top + 41, bay <= 1 || z >= 62 ? POLISHED_BASALT : CYAN_TERRACOTTA);
                if (a <= 4 && z <= 20) fill(out, top + 1, top + 9 - a / 2, AIR);
                if (z == 17) {
                    fill(out, top + 10, top + 11, WEATHERED_COPPER);
                    fill(out, top + 39, top + 40, EXPOSED_CUT_COPPER);
                    if (bay >= 2 && a < 52) {
                        set(out, top + 16, POLISHED_BLACKSTONE);
                        set(out, top + 36, POLISHED_BLACKSTONE);
                        fill(out, top + 17, top + 35, TINTED_GLASS);
                        if (bay == 3 || bay == 5) fill(out, top + 20, top + 32, OCHRE_FROGLIGHT);
                    }
                }
            }
            // The low transverse gallery conceals the whole nave until the east turn.
            if (z >= 21 && z <= 27) {
                fill(out, top + 7, top + 8, DEEPSLATE_TILES);
                if (x <= -6 || x >= 22) fill(out, top + 1, top + 6, stone);
            }
            if (z >= 28 && z <= 31) {
                fill(out, top + 1, top + roof, bay < 2 ? POLISHED_BASALT : stone);
                if (Math.abs(x - 16) <= 3) fill(out, top + 1, top + 5, AIR);
            }
            if (z >= 32 && z <= 61 && a < 54) {
                nave(out, x, z, top, stone);
            }
        }

        // Paired light wells project above the roofline so the gate reads from the road.
        if (a >= 8 && a <= 14 && z >= 13 && z <= 20) {
            fill(out, top + 1, top + 73, a == 8 || a == 14 ? POLISHED_BASALT : CYAN_TERRACOTTA);
            fill(out, top + 69, top + 70, WEATHERED_COPPER);
            if ((a == 11 && (z == 13 || z == 20)) || (a == 14 && z == 15)) {
                fill(out, top + 12, top + 65, OCHRE_FROGLIGHT);
            }
            if (a > 9 && a < 13) fill(out, top + 74, top + 79, DEEPSLATE_TILES);
            if (a == 11 && z == 16) fill(out, top + 80, top + 91, IRON_BARS);
        }
        if (z >= 14 && z <= 16 && a > 14 && bay <= z - 14) {
            fill(out, top + 1, top + 38, POLISHED_BASALT);
            fill(out, top + 6, top + 7, WEATHERED_COPPER);
        }
        if ((z == 9 || z == 15) && a == 4) {
            fill(out, top + 1, top + 5, POLISHED_BASALT);
            set(out, top + 6, OCHRE_FROGLIGHT);
            set(out, top + 7, SMOOTH_STONE_SLAB);
        }
        mask(out, x + 6, z - 10, top, 1);
        mask(out, x, z - 27, top, 1);
        mask(out, x, z - 56, top + 3, 4);

        // Follow the copper seam across two changes of direction, even with the lamps out of view.
        int d = Math.min(distance(x, z, 0, 6, 24), distance(z, x, 24, 0, 16));
        d = Math.min(d, distance(x, z, 16, 24, 43));
        d = Math.min(d, distance(z, x, 43, 0, 16));
        d = Math.min(d, distance(x, z, 0, 43, 47));
        if (d <= 2) set(out, top, d == 2 ? EXPOSED_CUT_COPPER : SMOOTH_STONE);
        if (d == 2 && (x + z) % 9 == 0) set(out, top, OCHRE_FROGLIGHT);
        if (x == 0 && z == 48) set(out, top + 1, SIGNAL_TEMPLE);
    }

    private static int distance(int across, int along, int centre, int start, int end) {
        return Math.max(Math.abs(across - centre), Math.max(start - along, along - end));
    }

    private static void nave(Material[] out, int x, int z, int top, Material stone) {
        int a = Math.abs(x);
        int dx = Math.abs((a + 10) % 13 - 6); // column centres at 9, 22, 35, 48
        int dz = Math.min(Math.abs(z - 36), Math.abs(z - 51));
        if (dx <= 2 || dz <= 2) {
            fill(out, top + 38, top + (a < 23 ? 50 : 41), DEEPSLATE_TILES);
            set(out, top + 38, WEATHERED_COPPER);
        }
        if (dx <= 3 && dz <= 3) {
            fill(out, top + 1, top + 2, stone);
            fill(out, top + 36, top + 37, POLISHED_BASALT);
            if (dx * dx + dz * dz <= 5) {
                fill(out, top + 3, top + 35, POLISHED_BASALT);
                set(out, top + 5, WEATHERED_COPPER);
                set(out, top + 33, WEATHERED_COPPER);
            }
            if (dx == 0 && dz == 3) set(out, top + 2, OCHRE_FROGLIGHT);
        }
        if (z >= 49 && a <= Math.min(14, z - 42)) {
            fill(out, top + 1, top + Math.min(3, z - 48), DEEPSLATE_TILES);
            if (z == 49 && a == 5) set(out, top + 1, OCHRE_FROGLIGHT);
        }
        if (a == 7 && z == 47) {
            fill(out, top + 20, top + 37, CHAIN);
            set(out, top + 19, WEATHERED_COPPER);
            fill(out, top + 17, top + 18, OCHRE_FROGLIGHT);
            set(out, top + 16, WEATHERED_COPPER);
        }
        if (a <= 16 && z == 61) {
            // Recessed arc of light behind the head, with a dark gap below each end.
            for (int h = 19; h <= 36; h++) {
                int radiusSquared = a * a + (h - 19) * (h - 19);
                if (radiusSquared >= 225 && radiusSquared < 265) set(out, top + h, OCHRE_FROGLIGHT);
            }
        }
    }

    private static void mask(Material[] out, int x, int z, int base, int scale) {
        int w = 3 * scale / 2;
        int a = Math.abs(x);
        if (a > w || Math.abs(z) > scale) return;
        if (z >= 0 || a < w) {
            fill(out, base + 1, base + 2 * scale, POLISHED_BASALT);
            set(out, base + 2 * scale, EXPOSED_CUT_COPPER);
        }
        fill(out, base + 2 * scale + 1, base + 6 * scale, LIGHT_GRAY_CONCRETE);
        if (a < w) fill(out, base + 6 * scale + 1, base + 7 * scale, LIGHT_GRAY_CONCRETE);
        if (z == -scale) {
            if (a >= scale && a < scale + Math.max(1, scale / 2)) {
                fill(out, base + 3 * scale + 1, base + 4 * scale, WEATHERED_COPPER);
                fill(out, base + 4 * scale + 1, base + 5 * scale, POLISHED_BLACKSTONE);
            }
            if (a == 0) set(out, base + 3 * scale, POLISHED_BLACKSTONE);
        }
    }

    private static void memorialRows(Material[] out, long seed, int x, int z, int top) {
        int row = Math.floorDiv(z, 13);
        int col = Math.floorDiv(x + 8, 17);
        int offset = Math.floorMod(x + 8, 17) - 8;
        long wear = hash(seed, col, row);
        if (Math.abs(x) > 111 || Math.abs(z) > 58 || Math.abs(z) < 12) return;
        if (col == 0) {
            if (row == -4) mask(out, x, z + 46, top, 1);
            return;
        }
        if ((wear & 7) == 0) return;
        int depth = Math.floorMod(z, 13);
        if (Math.abs(offset) > 6 || depth < 4 || depth > 6) return;
        int height = 4 - ((wear & 3) == 0 ? Math.max(0, offset - 3) : 0);
        fill(out, top + 1, top + height, POLISHED_ANDESITE);
        if (depth == 4 && offset % 2 == 0 && height > 2) {
            set(out, top + 2, DRAWER_CLOSED);
        }
        if (height == 4) set(out, top + 4, SMOOTH_STONE_SLAB);
    }
}
