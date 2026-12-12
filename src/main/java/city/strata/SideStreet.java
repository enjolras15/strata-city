package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Each narrow passage can be entered from either direction. Its two thresholds
 * break the kerb at s = +/-21, with a level footpath connecting them at u = 17. */
final class SideStreet {
    private SideStreet() {}

    static void draw(Material[] out, long key, int level, int s, int u, int y) {
        int a = Math.abs(s);
        if (Math.abs(u) > 3) {
            long wear = hash(key, s >> 1, u >> 1);
            if (Math.abs(u) == 4) set(out, y, DRAIN_GRATE);
            else if ((wear & 7) == 0) set(out, y, CRACKED_STONE_BRICKS);
            if (Math.abs(a - 21) <= 1 && u >= 4 && u <= 17)
                set(out, y, a == 21 ? EXPOSED_CUT_COPPER : SMOOTH_STONE);
        }
        switch (level) {
            case 3 -> siding(out, key, s, u, y);
            case 4 -> washLane(out, key, s, u, y);
            case 7 -> stillWater(out, key, s, u, y);
            default -> throw new IllegalArgumentException("No side street on level " + level);
        }
    }

    // Both halves of the carriage are still accessible. The gangway is dark;
    // at its far end a thin band of glass in the roof catches the light again.
    private static void siding(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s);
        int d = Math.abs(u - 17);
        boolean boarding = Math.abs(a - 21) <= 1;
        if (d <= 5) {
            // Lower the ballast so the undercarriage is visible from the ends.
            fill(out, y - 2, y, AIR);
            set(out, y - 3, s % 3 == 0 ? SPRUCE_PLANKS : TUFF);
            if (d == 3) set(out, y - 2, RIVET_PLATE);
            if (a < 28 && d <= 4) {
                if (a == 5 || a == 6 || a == 23 || a == 24)
                    set(out, y - 1, d == 3 ? POLISHED_BLACKSTONE : POLISHED_BASALT);
                set(out, y, d == 4 || a <= 1 ? RIVET_PLATE : SPRUCE_PLANKS);
                int roof = y + (d >= 3 ? 5 : 6);
                set(out, roof, a <= 1 ? POLISHED_BLACKSTONE : RIVET_PLATE);
                if (a <= 1) {
                    if (d >= 2) fill(out, y + 1, roof, DEEPSLATE_TILES);
                    if (d < 2) set(out, y + 4, POLISHED_BASALT);
                } else if (a == 27 || d == 4) {
                    boolean open = boarding && u == 13;
                    if (!open) {
                        fill(out, y + 1, y + 4, (key & 1) == 0 ? CYAN_TERRACOTTA : BROWN_TERRACOTTA);
                        set(out, y + 1, WEATHERED_COPPER);
                        if (a == 27 && d <= 2 || a >= 4 && a <= 24 && a % 5 != 0)
                            fill(out, y + 2, y + 3, GLASS);
                        if (a == 27 && d == 3) set(out, y + 2, CAGED_LAMP);
                    } else set(out, y + 4, CAGED_LAMP);
                } else if (d == 3 && a >= 4 && a <= 17) {
                    set(out, y + 4, DRAIN_GRATE);
                    if (a % 5 == 0) fill(out, y + 1, y + 4, IRON_BARS);
                    if (a % 5 == 4) set(out, y + 1, REST_SEAT);
                    if (a % 5 == 2 && (hash(key, s, u) & 3) == 0) set(out, y + 1, SPRUCE_PLANKS);
                } else if (d == 0 && a % 6 == 3) {
                    set(out, y + 5, a <= 6 ? POLISHED_BASALT : CAGED_LAMP);
                } else if (d == 1 && a > 9 && a < 24) set(out, roof, GLASS);
            }
            if (u == 12 && boarding) fill(out, y - 1, y, RIVET_PLATE);
        }
        if (u >= 5 && u <= 11 && a < 29) {
            if (u == 11) {
                fill(out, y - 2, y - 1, POLISHED_BASALT);
                set(out, y, a % 3 == 0 ? EXPOSED_CUT_COPPER : WHITE_TERRACOTTA);
            }
            int roof = y + 7 + (u - 5) / 3;
            fill(out, roof - 1, roof, a % 6 == 0 ? OXIDE_BEAM : RIVET_PLATE);
            if (u == 8 && a % 6 == 0) {
                fill(out, y + 1, roof - 2, OXIDE_BEAM);
                set(out, y + 5, CAGED_LAMP);
            }
            if (u == 6 && a <= 14 && a % 6 >= 2 && a % 6 <= 4)
                set(out, y + 1, a % 6 == 3 ? REST_SEAT : SPRUCE_PLANKS);
        }
        // A second track disappears into a row of sealed freight arches.
        if (u <= -6 && u >= -15)
            set(out, y, u == -8 || u == -13 ? RIVET_PLATE : s % 3 == 0 ? SPRUCE_PLANKS : TUFF);
        int span = Math.floorDiv(s + 8, 16);
        int r = Math.abs(s - span * 16);
        if (u <= -16 && a <= 36) {
            int height = 25 + (int) (hash(key, span, 30) & 15);
            if (r >= 6 || u <= -21) fill(out, y + 1, y + height, r >= 6 ? POLISHED_BASALT : DEEPSLATE_TILES);
            fill(out, y + 15 - r * r / 6, y + height, r >= 6 ? POLISHED_BASALT : GRAY_CONCRETE);
            if (u == -16 && r <= 4) fill(out, y + 18, y + 20, TINTED_GLASS);
            if (u == -21 && r == 0) set(out, y + 4, CAGED_LAMP);
        }
        if ((a == 30 || a == 31) && u >= -15 && u <= 22) {
            fill(out, y + 16, y + 17, OXIDE_BEAM);
            if (u == -15 || u == 22) fill(out, y + 1, y + 15, POLISHED_BASALT);
            if (u == 0 && a == 30) {
                fill(out, y + 10, y + 15, CHAIN);
                set(out, y + 9, CAGED_LAMP);
            }
        }
    }

    // Inward-facing tenements turn the back street into a shared drying yard.
    // Only a few homes have an open door. Above, the footbridges keep going.
    private static void washLane(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s);
        boolean near = u >= 6 && u <= 13;
        boolean far = u <= -6 && u >= -21;
        if (a <= 34 && (near || far)) {
            int lot = Math.floorDiv(s + 5, 10);
            int window = Math.abs(s - lot * 10);
            int floors = (near ? 3 : 6) + (int) (hash(key, lot, near ? 16 : 25) & 3);
            boolean portal = near && Math.abs(a - 21) <= 2;
            boolean outside = u == 6 || u == -6 || u == 13 || u == -21;
            for (int i = 0; i < floors; i++) {
                int base = y + i * 7;
                boolean lit = (hash(key, lot * 2 + (near ? 0 : 1), i) & 7) == 0;
                set(out, base + 7, POLISHED_BASALT);
                if (portal && i == 0) {
                    if (a == 21 && (u == 6 || u == 13)) set(out, base + 6, CAGED_LAMP);
                    continue;
                }
                if (outside || window == 5 || a == 34) {
                    fill(out, base + 1, base + 6, window == 5 ? POLISHED_BASALT : MUD_BRICKS);
                    if (outside && window < 4 && window > 0) {
                        fill(out, base + 2, base + 4, lit ? GLASS : TINTED_GLASS);
                        set(out, base + 1, RIVET_PLATE);
                    }
                    if (u == 13 && i == 0 && a <= 1) fill(out, base + 1, base + 4, AIR);
                } else if (lit && window == 0 && (u == 9 || u == -9)) set(out, base + 5, CAGED_LAMP);
            }
            if (near && a < 5) {
                set(out, y, SPRUCE_PLANKS);
                if (s == -4 && u >= 8 && u < 12) fill(out, y + 1, y + 3, BOOKSHELF);
                if (a == 1 && u == 8) set(out, y + 1, REST_SEAT);
                if (s == 0 && u == 9) {
                    fill(out, y + 5, y + 6, CHAIN);
                    set(out, y + 4, CAGED_LAMP);
                }
            }
        }
        if (a <= 34 && u >= 22) {
            fill(out, y + 1, y + 14, a % 8 == 0 ? OXIDE_BEAM : STONE_BRICKS);
            if (a % 8 > 1) fill(out, y + 8, y + 10, GLASS);
            if (a == 0 && u == 22) fill(out, y + 1, y + 13, WEATHERED_COPPER);
        }
        if (u >= 14 && u <= 21 && a <= 34) {
            if (u == 19) set(out, y, DRAIN_GRATE);
            if (u == 21 && a == 0) fill(out, y + 1, y + 3, WEATHERED_COPPER);
            if (u == 20 && a == 0) {
                set(out, y + 1, WATER_CAULDRON);
                set(out, y + 3, EXPOSED_CUT_COPPER);
            }
            if (u == 20 && a >= 1 && a <= 3) set(out, y + 1, a == 3 ? CAULDRON : SPRUCE_PLANKS);
            if (a <= 16 && a % 6 == 3) {
                int drop = Math.min(21 - u, u - 14) / 2;
                int height = y + 9 - drop;
                set(out, height, IRON_BARS);
                if ((u == 15 || u == 16 || u >= 18 && u <= 20) && (hash(key, s, u / 3) & 7) != 0)
                    fill(out, height - (u < 18 ? 2 : 4), height - 1,
                        u < 18 ? WHITE_TERRACOTTA : LIGHT_GRAY_CONCRETE);
            }
        }
        if (u >= -5 && u <= 5 && a >= 9 && a <= 12) {
            for (int h = 14; h <= 21; h += 7) {
                fill(out, y + h - 1, y + h, RIVET_PLATE);
                if (a == 9 || a == 12) set(out, y + h + 1, IRON_BARS);
                if (u == 0 && a == 10) set(out, y + h - 2, CAGED_LAMP);
            }
        }
    }

    // A broken annulus hanging over a basin. From the road its missing pieces
    // disappear against the ribs behind it; from the water the sky shows through.
    private static void stillWater(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s);
        boolean path = Math.abs(a - 21) <= 1 && u > 3 || a <= 22 && Math.abs(u - 17) <= 1;
        if (a <= 31 && u >= 6 && u <= 21 && !path) {
            set(out, y - 2, a % 10 == 0 && u == 9 ? SEA_LANTERN : POLISHED_BLACKSTONE);
            fill(out, y - 1, y, WATER);
        }
        if (path) {
            set(out, y, a % 7 == 0 && u == 17 ? CAGED_LAMP : SMOOTH_STONE);
            if (u == 16 || u == 18) set(out, y, RIVET_PLATE);
        }
        if (a <= 2 && u == 15) {
            fill(out, y - 1, y, POLISHED_BASALT);
            set(out, y + 1, a == 0 ? DRIP_STONE : SMOOTH_STONE_SLAB);
        }
        if (u >= 10 && u <= 12 && a <= 18) {
            int breakSide = (key & 1) == 0 ? 1 : -1;
            for (int h = 2; h <= 38; h++) {
                int v = h - 20, r = s * s + v * v;
                if (r > 324 || r < 225 || breakSide * s > 7 && v < -6 - (hash(key, s, u) & 3)) continue;
                set(out, y + h, r < 254 ? WEATHERED_COPPER : r > 295 ? POLISHED_BASALT : RIVET_PLATE);
                if ((a == 0 || v == 0) && r == 256) set(out, y + h, CAGED_LAMP);
            }
        }
        if (a <= 1 && u == 11) {
            if (s == 0) fill(out, y + 10, y + 35, CHAIN);
            fill(out, y + 8, y + 9, EXPOSED_CUT_COPPER);
            if (s == 0) set(out, y + 7, CAGED_LAMP);
        }
        if (a <= 26 && u >= 10 && u <= 12) {
            fill(out, y + 49, y + 51, POLISHED_BASALT);
            if (a == 25) fill(out, y - 1, y + 48, DEEPSLATE_TILES);
            if (a == 10 && u == 11) fill(out, y + 35, y + 48, CHAIN);
        }
        if (u <= -7 && a <= 33 && a % 6 <= 1) {
            int height = y + 53 + (int) (hash(key, s / 6, 42) & 15);
            if (u <= -18) fill(out, y + 1, height, DEEPSLATE_TILES);
            else {
                int foot = y + 8 + (18 + u) * 2;
                fill(out, foot, foot + 3, POLISHED_BASALT);
                if (u == -8) {
                    fill(out, y + 5 + a / 2, foot, CHAIN);
                    set(out, y + 4 + a / 2, CAGED_LAMP);
                }
            }
        }
    }
}
