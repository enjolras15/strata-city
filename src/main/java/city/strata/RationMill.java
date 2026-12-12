package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A disused mill on the lip of the light well. The road failed between the
 * receiving tanks and the ovens, but their supply lines still span the gap. */
final class RationMill {
    private RationMill() {}

    static void draw(Material[] out, long seed, int u, int v, int top) {
        int a = Math.abs(v);
        long stain = hash(seed, u >> 2, v >> 2);
        Material skin = (stain & 7) == 0 ? TUFF : LIGHT_GRAY_CONCRETE;
        if (u <= 28) receivingDock(out, u, v, top, seed, skin);
        if (u >= 45) {
            landing(out, u, v, top, seed, skin);
            if (u >= 57 && u <= 91 && a <= 21) hall(out, u, v, top, skin);
        }

        // The large vertical vessels sharing the end piers are visible from the avenue.
        int side = v < 0 ? -1 : 1;
        if (u < 25) {
            silo(out, u - 15, a - 25, top, 23 + (int) (hash(seed, 15, side) & 7), 8, CYAN_TERRACOTTA);
        } else if (u > 54) {
            int center = u < 75 ? 65 : 84;
            int height = (side < 0 ? 49 : 36) + (int) (hash(seed, center, side) & 15);
            silo(out, u - center, a - 33, top, height, 9, skin);
        }
        feeders(out, u, v, top, stain);
    }

    private static void receivingDock(Material[] out, int u, int v, int top, long seed, Material skin) {
        int a = Math.abs(v);
        int width = Math.min(15, 5 + u);
        // A short covered drive opens onto the loading apron. Beyond it the road
        // projects over empty space, its reinforcing bars exposed at the tear.
        int edge = (a <= 4 ? 26 : 20) - (int) (hash(seed, v, 0) & 3);
        if (a <= width && u <= edge) {
            fill(out, top - (a == 4 || u == 12 ? 6 : 3), top - 1, GRAY_CONCRETE);
            set(out, top, u >= edge - 1 ? CRACKED_STONE_BRICKS : skin);
            if (a == width || a == 4 && u >= 21) set(out, top + 1, IRON_BARS);
            if (u >= 25 && (v & 1) == 0) set(out, top - 2, IRON_BARS);
            if (u == 16 && v >= 0 && v <= 10 || v == 10 && u >= 16) {
                set(out, top, v == 0 || v == 10 && u == 16 ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
            }
            // A low stop leaves a view across the gap but catches a vehicle.
            if (u == 20 && a < 5) {
                set(out, top + 1, a % 2 == 0 ? EXPOSED_CUT_COPPER : POLISHED_BLACKSTONE);
                if (a == 4) {
                    set(out, top + 2, POLISHED_BASALT);
                    set(out, top + 3, OCHRE_FROGLIGHT);
                }
            }
            if (u == 16 && v == 7) set(out, top + 1, SMOOTH_STONE_SLAB);
            if (u >= 4 && u <= 12 && a <= 6) {
                fill(out, top + 7, top + 8, a == 6 ? DEEPSLATE_TILES : GRAY_CONCRETE);
                if (a == 5 && u % 4 == 0) {
                    fill(out, top + 1, top + 6, POLISHED_BASALT);
                    set(out, top + 3, SEA_LANTERN);
                }
                if (u == 12 && a < 5) set(out, top + 6, EXPOSED_CUT_COPPER);
            }
        } else if (a <= 4 && u <= edge + 2 && (v & 1) == 0) {
            set(out, top - 2, IRON_BARS);
        }
        if (u >= 10 && u <= 20 && a <= 33) {
            fill(out, top - 12, top - 8, DEEPSLATE_TILES);
            if (a <= 15 && u <= 17) fill(out, top - 7, top - 3, TUFF);
            if (a >= 10 && a <= 18) fill(out, top - 33, top - 12, POLISHED_BASALT);
        }
    }

    private static void landing(Material[] out, int u, int v, int top, long seed, Material skin) {
        int a = Math.abs(v);
        int edge = a <= 4 ? 45 + (int) (hash(seed, 1, v) & 3) : 50;
        if (u >= edge && a <= Math.min(23, u - 35)) {
            fill(out, top - 5, top - 1, GRAY_CONCRETE);
            set(out, top, u < edge + 2 ? CRACKED_STONE_BRICKS : skin);
            if (u == 54 && v >= 0 && v <= 10 || v == 10 && u <= 54) {
                set(out, top, u == 54 && (v == 10 || v == 0) ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
            }
            if (a == 23 || u == 94 || u == 50 && a > 5 && Math.abs(v - 10) > 2)
                set(out, top + 1, IRON_BARS);
        }
        if (u >= 57 && u <= 92) {
            int dx = Math.min(Math.abs(u - 65), Math.abs(u - 84));
            if (dx <= 6 && a <= 41) fill(out, top - 15, top - 5, DEEPSLATE_TILES);
            if (dx <= 4 && a >= 17 && a <= 26) {
                fill(out, top - 33, top - 15, POLISHED_BASALT);
                fill(out, top - 24, top - 22, EXPOSED_CUT_COPPER);
            }
        }
    }

    private static void silo(Material[] out, int x, int z, int top, int height, int radius, Material skin) {
        int r2 = x * x + z * z;
        if (r2 > (radius + 1) * (radius + 1)) return;
        int roof = top + height;
        int dist = (int) Math.round(Math.sqrt(r2));
        if (dist <= radius) {
            fill(out, top - 9, top + 2, DEEPSLATE_TILES);
            if (dist >= radius - 1) {
                fill(out, top + 3, roof - 1, x == 0 || z == 0 ? POLISHED_ANDESITE : skin);
                if (x >= -2 && x <= 2) fill(out, roof - 6, roof - 4, GRAY_CONCRETE);
            }
            int cap = roof + (radius - dist) / 2;
            fill(out, roof, cap, CYAN_TERRACOTTA);
            if (dist <= 1) {
                fill(out, cap, roof + 8, POLISHED_BASALT);
                set(out, roof + 9, EXPOSED_CUT_COPPER);
            }
        }
        if (dist >= radius - 1) {
            for (int y = top + 4; y <= roof - 4; y += 11)
                set(out, y, y == top + 4 ? EXPOSED_CUT_COPPER : POLISHED_BLACKSTONE);
            set(out, roof, DEEPSLATE_TILES);
            if (dist > radius) set(out, roof + 1, IRON_BARS);
            if (x == 0 && z < 0) fill(out, top + 1, roof, IRON_BARS);
        }
    }

    private static void feeders(Material[] out, int u, int v, int top, long stain) {
        int a = Math.abs(v);
        if (u >= 16 && u <= 54) {
            // Crown flush with both aprons. A barely raised sleeve is enough
            // to feel the joints underfoot without a jump above the shaft.
            int d = Math.abs(v - 10);
            boolean sleeve = (u - 18) % 9 == 0;
            if (d <= (sleeve ? 4 : 3)) {
                int drop = d < 2 ? 0 : d - 1;
                fill(out, top - 6 + drop - (sleeve ? 1 : 0), top - drop,
                    sleeve ? EXPOSED_CUT_COPPER : (stain & 15) == 0 ? GRAY_CONCRETE : CYAN_TERRACOTTA);
                if (sleeve && d < 2) set(out, top + 1, SMOOTH_STONE_SLAB);
                if (sleeve && d == 3) set(out, top - 1, OCHRE_FROGLIGHT);
            }
            if (v == 16 || v == 18) set(out, top - 8, WEATHERED_COPPER);
            if (u % 9 == 0 && v >= 10 && v <= 18) set(out, top - 8, POLISHED_BASALT);
        }
        // A high return line with the silhouette of a valve above each tank bank.
        if (u >= 15 && u <= 65) {
            int rise = v < 0 ? 18 : 10;
            int depth = Math.abs(a - 26);
            if (depth <= 3) {
                int h = depth == 3 ? 1 : depth == 2 ? 2 : 3;
                if ((u - 15) % 12 == 0) h++;
                fill(out, top + rise - h, top + rise + h,
                    (u - 15) % 12 == 0 ? EXPOSED_CUT_COPPER : POLISHED_ANDESITE);
            }
            int valve = v < 0 ? 27 : 39;
            if (u == valve && depth <= 4) {
                if (depth == 0) fill(out, top + rise + 4, top + rise + 13, POLISHED_BASALT);
                for (int k = -4; k <= 4; k++) {
                    int r2 = k * k + depth * depth;
                    if (k == 0 || r2 >= 12 && r2 <= 20)
                        set(out, top + rise + 9 + k, EXPOSED_CUT_COPPER);
                }
            }
            if (Math.abs(u - valve) == 1 && depth == 0) set(out, top + rise + 9, POLISHED_BLACKSTONE);
            if (v < 0 && Math.abs(a - 12) <= 2) {
                int half = a == 12 ? 2 : 1;
                int offset = Math.min(0, Math.min(u - 25, 53 - u));
                fill(out, top + 8 + offset - half, top + 8 + offset + half,
                    u % 10 == 0 ? WEATHERED_COPPER : GRAY_CONCRETE);
            }
        }
    }

    private static void hall(Material[] out, int u, int v, int top, Material skin) {
        int a = Math.abs(v);
        int arch = top + 15 + Math.min(5, (21 - a) / 3);
        boolean rib = (u - 57) % 7 == 0 || u == 91;
        boolean end = u == 57 || u == 91;
        if (end || a >= 20) {
            // The dense outer casing gives way to high strips of dusty glass.
            fill(out, top + 1, arch, rib && a >= 20 ? POLISHED_BASALT : skin);
            if (a < 19 && end && a % 5 != 0 || !end && !rib) {
                fill(out, top + 8, top + 12, TINTED_GLASS);
                set(out, top + 7, GRAY_CONCRETE);
            }
            if (u == 57 && a <= 4) {
                fill(out, top + 1, top + 6, AIR);
                set(out, top + 7, a < 3 ? OCHRE_FROGLIGHT : DEEPSLATE_TILES);
            }
        }
        if (u == 57 && (a == 5 || a == 6)) {
            fill(out, top + 1, top + 7, POLISHED_BASALT);
            fill(out, top + 2, top + 4, EXPOSED_CUT_COPPER);
        }
        fill(out, arch - 1, arch, rib ? POLISHED_BLACKSTONE : a <= 2 ? GLASS : GRAY_CONCRETE);
        if (rib) {
            fill(out, arch - 3, arch - 2, POLISHED_BASALT);
            if (a == 19) fill(out, top + 1, arch, POLISHED_BASALT);
            if (!end && (a == 11 || v == 1)) {
                fill(out, top + 8, arch - 2, CHAIN);
                set(out, top + 7, OCHRE_FROGLIGHT);
            }
        }
        if (u <= 58 || u >= 90 || a >= 19) return;

        // Empty growing beds under parallel feed lines, with a space to work
        // on both sides of the former production line.
        if (u >= 61 && u <= 87 && a >= 8 && a <= 17) {
            int row = (a - 8) % 5;
            boolean rim = row == 0 || row == 3 || u == 61 || u == 87;
            if (row != 4) {
                set(out, top + 1, rim ? STONE_BRICKS : MUD_BRICKS);
                if (rim) set(out, top + 2, SMOOTH_STONE_SLAB);
            }
            if (row == 1) {
                set(out, top + 5, u % 7 == 0 ? SEA_LANTERN : WEATHERED_COPPER);
                if (rib) fill(out, top + 6, arch - 3, CHAIN);
            }
        }
        if (v == 0) set(out, top, u % 4 == 2 ? EXPOSED_CUT_COPPER : POLISHED_ANDESITE);
        station(out, u, v, top);
    }

    private static void station(Material[] out, int u, int v, int top) {
        int center = u < 70 ? 66 : u < 78 ? 74 : 82;
        int d = Math.abs(center - u);
        if (d > 2 || v > -2 || v < -6) return;
        if (center == 66) {
            // Tapered hopper, discharging into the collection bin.
            if (v <= -3) {
                fill(out, top + 4 + d, top + 10, CYAN_TERRACOTTA);
                set(out, top + 10, EXPOSED_CUT_COPPER);
                if (d == 2 && (v == -3 || v == -6)) fill(out, top + 1, top + 6, POLISHED_BASALT);
                if (d == 0 && v == -3) fill(out, top + 1, top + 4, POLISHED_BLACKSTONE);
            }
        } else if (center == 74) {
            if (v >= -4) {
                set(out, top + 1, d < 2 ? WHITE_TERRACOTTA : SPRUCE_PLANKS);
                if (d == 2) set(out, top + 2, SMOOTH_STONE_SLAB);
            }
        } else {
            if (v <= -3) {
                fill(out, top + 1, top + 5, d == 2 ? DEEPSLATE_TILES : BROWN_TERRACOTTA);
                if (v == -3 && d < 2) set(out, top + 2, OCHRE_FROGLIGHT);
                if (d <= 1 && v <= -4) {
                    fill(out, top + 6, top + 31, POLISHED_BASALT);
                    set(out, top + 28, EXPOSED_CUT_COPPER);
                    set(out, top + 32, POLISHED_BLACKSTONE);
                }
            }
        }
        if (v == -2) {
            if (d == 0) set(out, top + 1, center == 66 ? FLOUR_BIN : center == 74 ? KNEADING_TABLE : RATION_OVEN);
            if (d == 1) set(out, top, OCHRE_FROGLIGHT);
        }
    }
}
