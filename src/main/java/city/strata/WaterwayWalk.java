package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Short walks through the working parts of three different streets. Both ends
 * meet the vehicle lane; the busiest stretch is hidden from it by the services. */
final class WaterwayWalk {
    private WaterwayWalk() {}

    static void draw(Material[] out, long key, int level, int s, int u, int y) {
        int a = Math.abs(s);
        long wear = hash(key, s >> 1, u >> 1);
        if (Math.abs(u) > 3 && a < 37) {
            if (Math.abs(u) == 4 || a == 34)
                set(out, y, (wear & 3) == 0 ? CRACKED_STONE_BRICKS : RIVET_PLATE);
            if (a >= 27 && a <= 29 && u >= 4 && u <= 14) {
                set(out, y, a != 28 ? RIVET_PLATE : u == 5 || u == 13 ? CAGED_LAMP : EXPOSED_CUT_COPPER);
            }
        }
        switch (level) {
            case 1 -> sluice(out, key, a, u, y);
            case 2 -> condenser(out, key, s, u, y);
            case 5 -> feedLine(out, key, s, u, y);
            default -> throw new IllegalArgumentException("No water service on level " + level);
        }
    }

    // A narrow grated inspection walk passes between two live overflows.
    // Water covers only the top block of the pool, so swimmers can walk out.
    private static void sluice(Material[] out, long key, int a, int u, int y) {
        int d = Math.abs(u);
        if (d >= 6 && d <= 21 && a <= 31) {
            boolean walk = u > 0 && (Math.abs(u - 13) <= 1 && a <= 28 || a >= 27 && a <= 29 && u <= 14);
            if (!walk) {
                set(out, y - 1, d == 15 && a % 9 == 0 ? SEA_LANTERN : CYAN_TERRACOTTA);
                set(out, y, WATER);
            } else if (a < 27) {
                set(out, y, u != 13 ? RIVET_PLATE : a % 7 == 0 ? CAGED_LAMP : DRAIN_GRATE);
            }
        }
        int drop = 18 + (int) (key & 7);
        // Concrete cheeks carry the hoist drum, rails and the counterweights.
        if (a >= 12 && a <= 15 && d >= 5 && d <= 21) {
            if (d <= 7 || d >= 18) {
                int height = drop + (d >= 18 ? 34 : 8);
                fill(out, y, y + height, a == 13 ? POLISHED_BASALT : LIGHT_GRAY_CONCRETE);
                if (a == 13 && d == 5) {
                    fill(out, y + 4, y + 8, SEA_LANTERN);
                    fill(out, y + 10, y + height - 1, WEATHERED_COPPER);
                }
            }
            fill(out, y + drop - 3, y + drop + 2, RIVET_PLATE);
        }
        if (d >= 20 && d <= 22 && a <= 12) {
            fill(out, y, y + drop + 29, d == 20 && a % 4 == 0 ? POLISHED_BASALT : CYAN_TERRACOTTA);
            for (int h = 4; h < drop + 28; h += 7) set(out, y + h, OXIDE_BEAM);
        }
        if (a >= 12 && a <= 14 && d <= 18) {
            fill(out, y + drop + 3, y + drop + 5, a == 13 ? POLISHED_BASALT : OXIDE_BEAM);
            if (d == 3 && a == 13) {
                fill(out, y + 10, y + drop + 2, CHAIN);
                set(out, y + 9, CAGED_LAMP);
            }
        }
        if (a <= 12 && d >= 8 && d <= 18) {
            fill(out, y + drop, y + drop + 2, a % 6 == 0 ? OXIDE_BEAM : POLISHED_BASALT);
            // Each slit is closed on all four sides at source height.
            int line = Math.min(Math.abs(d - 10), Math.abs(d - 16));
            int width = u > 0 ? (d < 13 ? 6 : 9) : 3 + (int) (key >> 4 & 3);
            if (line <= 1 && a <= width + 1 && (u > 0 || d == 10 || d == 9 || d == 11)) {
                boolean edge = line == 1 || a > width;
                set(out, y + drop - 1, edge ? WEATHERED_COPPER : WATER);
                if (!edge) fill(out, y + 1, y + drop - 2, FALLING_WATER);
            }
            if (d == 13 && a == 0) set(out, y + drop - 1, SEA_LANTERN);
        }
    }

    // A shell of closely spaced cooling fins opens into a small dry recess.
    // Three different vessels catch drops from a broken return beneath it.
    private static void condenser(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s), d = Math.abs(u);
        int bed = 13 + (int) (key & 3);
        int rib = Math.floorMod(s + 2, 5);
        if (a <= 23 && d >= 5 && d <= 21) {
            if (d <= 8 || d >= 19) {
                int h = bed + 13 + (int) (hash(key, s >> 3, d >> 3) & 7);
                if (rib <= 1) {
                    fill(out, y + 1, y + h, rib == 0 ? RIVET_PLATE : POLISHED_BASALT);
                    set(out, y + 3, OXIDE_BEAM);
                    if (d == 5 && rib == 0) fill(out, y + 7, y + bed - 1, CAGED_LAMP);
                } else if (d == 7 || d == 20) {
                    fill(out, y + 1, y + 9, TINTED_GLASS);
                }
            }
            if (d >= 9 && d <= 18) {
                set(out, y, d == 10 || d == 17 ? DRAIN_GRATE : BROWN_TERRACOTTA);
                fill(out, y + 9, y + 10, rib <= 1 ? OXIDE_BEAM : RIVET_PLATE);
                if (a % 10 == 0 && d == 15) set(out, y + 8, CAGED_LAMP);
            }
        }
        // Stagger the return headers so the road opens to the sky in between.
        if (Math.abs(a - 15) <= 4 && d <= 20) {
            int h = y + bed + (s > 0 ? 5 : 0);
            int cut = Math.max(0, Math.abs(a - 15) - 2);
            int collar = d % 9 == 4 ? 1 : 0;
            fill(out, h - 4 + cut - collar, h + 4 - cut + collar,
                    collar != 0 ? EXPOSED_CUT_COPPER : CYAN_TERRACOTTA);
        }
        if (a <= 8 && u >= 10 && u <= 16) {
            set(out, y, SPRUCE_PLANKS);
            if (u == 11) {
                set(out, y + 7, a % 3 == 0 ? WEATHERED_COPPER : POLISHED_BASALT);
                if (a == 8) set(out, y + 8, OXIDE_BEAM);
                if (a == 3 || a == 0) set(out, y + 1, s < 0 ? DRIP_TIN : s > 0 ? DRIP_STONE : DRIP_WOOD);
            }
            if (u == 16 && a == 1) set(out, y + 1, REST_SEAT);
        }
    }

    // The floor of the loading bay is gone. A pair of shallow ramps follows
    // the surviving feed line up to the inspection platform by the handwheel.
    private static void feedLine(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s), d = Math.abs(u);
        if (u >= 6 && u <= 21 && a <= 24) {
            int depth = Math.min(10, 25 - a);
            fill(out, y - 11, y - depth, DEEPSLATE_TILES);
            fill(out, y - depth + 1, y, AIR);
            if (u == 7 || u == 19) set(out, y - depth, a % 6 == 0 ? CAGED_LAMP : WEATHERED_COPPER);
        }
        if (u >= 9 && u <= 17 && a <= 26) {
            int reach = Math.min(14, 26 - a);
            int rise = reach / 2;
            int bevel = Math.max(0, Math.abs(u - 13) - 2);
            boolean joint = a == 12 || a == 25 || a == 4;
            fill(out, y + rise - 7 + bevel, y + rise - bevel,
                    joint ? OXIDE_BEAM : a <= 12 ? WEATHERED_COPPER : CYAN_TERRACOTTA);
            if (bevel == 0) {
                if (u == 13) set(out, y + rise, joint ? CAGED_LAMP : RIVET_PLATE);
                if ((reach & 1) != 0) set(out, y + rise + 1, SMOOTH_STONE_SLAB);
            }
        }
        if (a <= 6 && u >= 8 && u <= 17) {
            fill(out, y + 6, y + 7, u == 13 ? RIVET_PLATE : DRAIN_GRATE);
            if (u == 8 || u == 17) set(out, y + 8, IRON_BARS);
            if (u == 9 && a == 4) set(out, y + 8, CAGED_LAMP);
        }
        // The immense wheel is visible from below, but only level with the
        // pipe is the spindle through the wall visible behind its spokes.
        if (a <= 11 && u >= 18 && u <= 23) {
            if (u >= 22) {
                fill(out, y - 10, y + 26, a >= 9 ? POLISHED_BASALT : RIVET_PLATE);
                if (a <= 7) fill(out, y + 20, y + 22, TINTED_GLASS);
            }
            for (int h = -8; h <= 8; h++) {
                int r = s * s + h * h;
                if (r <= 5) set(out, y + 10 + h, EXPOSED_CUT_COPPER);
                else if (u <= 19 && r <= 68 && (r >= 49 || h == 0 || a == 0 || a == Math.abs(h)))
                    set(out, y + 10 + h, OXIDE_BEAM);
            }
        }
        if (a <= 25 && u <= -5) {
            int centre = Math.floorDiv(s + 6, 12);
            int offset = Math.abs(s - centre * 12);
            int radius = (u + 13) * (u + 13) + offset * offset;
            if (radius <= 27) {
                int h = 38 + (int) (hash(key, centre, 92) & 31);
                fill(out, y + 1, y + h, CYAN_TERRACOTTA);
                for (int j = 4; j <= h; j += 9) set(out, y + j, OXIDE_BEAM);
                if (radius <= 12) fill(out, y + h + 1, y + h + 3, RIVET_PLATE);
            }
        }
    }
}
