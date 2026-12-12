package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A snow-filled reading room under a broken iris. The two lending aisles
 * wrap round the closed catalogue and meet below the suspended reflector. */
final class SnowLibrary {
    private SnowLibrary() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        if (Math.abs(z) <= 5) return;
        int a = Math.abs(x);
        long wear = hash(seed, x >> 2, z >> 2);
        if ((wear & 7) < 5 && a > 6) set(out, top + 1, SNOW);
        if (z < 0) {
            roadside(out, a, -z, top, wear);
            return;
        }

        int v = z - 37;
        int b = Math.abs(v);
        int r = radius(x, v);
        if (r <= 26) {
            readingRoom(out, x, v, r, top, wear);
        } else if (a >= 40 && a <= 80 && b <= 20) {
            repository(out, seed, x, a - 60, v, top, wear);
        } else if (a <= 40 && b <= 4) {
            link(out, a, b, top);
        } else if (a >= 6 && a <= 7 && z <= 11) {
            fill(out, top + 1, top + (z == 8 ? 6 : 1), POLISHED_BASALT);
            if (z == 8) fill(out, top + 4, top + 5, OCHRE_FROGLIGHT);
        }
        // Spent book carriers and their loading bays thin out toward both ends.
        if (a > 81 && a <= 113 && z >= 16 && z <= 49) {
            int bay = (a - 82) % 8;
            if (bay <= 4 && (wear & 3) != 0) {
                fill(out, top + 1, top + 2, bay == 0 || bay == 4 ? POLISHED_BASALT : TUFF);
                set(out, top + 3, SNOW);
            }
        }
        if (z <= 18 && a <= 1 || z >= 17 && z <= 19 && a <= 9
                || z >= 18 && z <= 38 && a >= 8 && a <= 10 || z >= 37 && z <= 39 && a <= 9) {
            boolean line = x == 0 && z <= 18 || z == 18 || a == 9 || z == 38;
            boolean lamp = z == 18 && (a == 0 || a == 9) || a == 9 && (z == 28 || z == 38);
            set(out, top, lamp ? OCHRE_FROGLIGHT : line ? EXPOSED_CUT_COPPER : SMOOTH_STONE);
            set(out, top + 1, AIR);
        }
        if (x == 0 && z == 40) set(out, top + 1, SIGNAL_LIBRARY);
    }

    private static int radius(int x, int z) {
        return (int) Math.round(Math.sqrt(x * x + z * z));
    }

    private static void readingRoom(Material[] out, int x, int v, int r, int top, long wear) {
        int a = Math.abs(x), b = Math.abs(v);
        boolean rib = Math.min(a, b) <= 1 || Math.abs(a - b) <= 1;
        boolean window = !rib && Math.min(a, b) >= 5 && Math.abs(a - b) >= 4;
        boolean breach = x > 7 && v > 4 && r < 24 && x + v < 33 + (wear & 3);
        Material facade = (wear & 7) == 0 ? TUFF : LIGHT_GRAY_CONCRETE;
        set(out, top + 1, AIR);
        set(out, top, r <= 12 ? (r == 11 || r == 5 ? WEATHERED_COPPER : STONE_BRICKS) : SPRUCE_PLANKS);

        // Seven circular balconies. A pair of service ladders reaches all of them.
        if (r >= 15) {
            for (int deck = 0; deck < 7; deck++) {
                int y = top + deck * 9;
                if (r >= 24) {
                    fill(out, y + 1, y + 8, rib ? POLISHED_BASALT : facade);
                    if (window && deck > 0) fill(out, y + 2, y + 7, GLASS);
                    if (deck == 0 && v < 0 && a <= 5 || b <= 3 && (deck == 0 || deck == 2 || deck == 4))
                        fill(out, y + 1, y + 6, AIR);
                }
                if (r == 19 || r == 20) {
                    boolean aisle = a <= 3 || b <= 3 || Math.abs(a - b) <= 2;
                    if (!aisle && deck > 0) {
                        fill(out, y + 1, y + 7, (wear + deck & 7) == 0 ? SPRUCE_PLANKS : BOOKSHELF);
                        set(out, y + 4, BROWN_TERRACOTTA);
                    }
                }
                if (r == 15 && deck > 0) {
                    set(out, y + 1, IRON_BARS);
                    if (rib) {
                        fill(out, y + 1, y + 8, POLISHED_BASALT);
                        set(out, y + 3, OCHRE_FROGLIGHT);
                    }
                }
                if (deck < 6 || r >= 16) {
                    set(out, y + 8, rib || r == 15 ? DEEPSLATE_TILES : GRAY_CONCRETE);
                    set(out, y + 9, r >= 23 ? WEATHERED_COPPER : SPRUCE_PLANKS);
                    if (r == 17 && rib) set(out, y + 8, OCHRE_FROGLIGHT);
                }
            }
            if (a == 21 && v == -1) fill(out, top + 1, top + 55, POLISHED_BASALT);
            if (a == 21 && v == 0) fill(out, top + 1, top + 55, LADDER_SOUTH);
        }

        // The front arc is blind at street level. Its two cutaways are lit by
        // the floor inlay, and open up into the full height of the room.
        if (r >= 13 && r <= 16) {
            boolean entry = v < 0 && a >= 7 && a <= 11 || b <= 3 || v > 0 && a <= 2;
            fill(out, top + 1, top + 7, rib ? POLISHED_BASALT : BOOKSHELF);
            set(out, top + 4, rib ? WEATHERED_COPPER : SPRUCE_PLANKS);
            if (entry) {
                fill(out, top + 1, top + 5, AIR);
                set(out, top + 6, r == 13 || r == 16 ? OCHRE_FROGLIGHT : BROWN_TERRACOTTA);
            }
            set(out, top + 8, DEEPSLATE_TILES);
        }
        if (r < 13) {
            if (r >= 5 && r < 10 && (wear & 7) < 5) set(out, top + 1, SNOW);
            if (v == 6 && a >= 2 && a <= 5) set(out, top + 1, SPRUCE_PLANKS);
            if (v == 8 && (a == 2 || a == 4)) set(out, top + 1, REST_SEAT);
            if (v == 3 && a >= 1 && a <= 2) set(out, top + 1, SMOOTH_STONE_SLAB);
        }
        // The broken dome and surviving opaque shutters leave one asymmetric
        // opening. Suspension points lie on the unbroken cardinal ribs.
        if (r >= 10 && (!breach || rib)) {
            int crown = top + 64 + (26 - r) / 2;
            if (r >= 24 || rib) fill(out, top + 63, crown, POLISHED_BASALT);
            fill(out, crown, crown + 2, rib ? DEEPSLATE_TILES : CYAN_TERRACOTTA);
            if (r == 10 || r == 11) fill(out, crown + 3, crown + 5, WEATHERED_COPPER);
            if (r > 11 && (wear & 3) != 0) set(out, crown + 3, SNOW);
            if (r >= 24 && rib) {
                int fin = top + 73 + (Math.min(a, b) <= 1 ? 14 : 0);
                fill(out, crown + 3, fin, POLISHED_BASALT);
                if (r == 25) fill(out, fin + 1, fin + 6, IRON_BARS);
                if (r == 26) fill(out, fin - 4, fin - 2, SEA_LANTERN);
            }
        }
        reflector(out, a, b, r, top);
    }

    private static void reflector(Material[] out, int x, int z, int r, int top) {
        boolean spoke = x == 0 || z == 0;
        if (r == 12 && spoke) fill(out, top + 24, top + 64, CHAIN);
        if (r <= 12 && spoke) fill(out, top + 22, top + 23, POLISHED_BASALT);
        if (r == 9 || r == 10) {
            fill(out, top + 21, top + 24, EXPOSED_CUT_COPPER);
            set(out, top + 20, Math.min(x, z) % 3 == 1 ? OCHRE_FROGLIGHT : IRON_BLOCK);
        }
        if (r <= 2) {
            fill(out, top + 17, top + 26, r == 2 ? POLISHED_BLACKSTONE : EXPOSED_CUT_COPPER);
            set(out, top + 16, r <= 1 ? OCHRE_FROGLIGHT : IRON_BLOCK);
        }
    }

    private static void link(Material[] out, int a, int b, int top) {
        for (int deck = 0; deck <= 36; deck += 18) {
            int y = top + deck;
            set(out, y, b == 4 ? DEEPSLATE_TILES : POLISHED_ANDESITE);
            if (b == 4) {
                set(out, y + 1, IRON_BARS);
                if (a % 6 == 0) fill(out, y + 1, y + 17, POLISHED_BASALT);
            }
            if (deck == 0 && b < 4) set(out, y + 1, AIR);
        }
    }

    private static void repository(Material[] out, long seed, int x, int u, int v, int top, long wear) {
        int r = radius(u, v);
        if (r > 20) return;
        int a = Math.abs(u), b = Math.abs(v);
        int height = 45 + (int) ((hash(seed, Integer.signum(x), 3) & 3) * 9);
        boolean rib = a <= 1 || b <= 1 || Math.abs(a - b) <= 1;
        set(out, top + 1, AIR);
        for (int h = 0; h < height; h += 9) {
            int y = top + h;
            if (r >= 18) {
                fill(out, y + 1, y + 8, rib ? POLISHED_BASALT : GRAY_CONCRETE);
                if (!rib) fill(out, y + 3, y + 6, TINTED_GLASS);
                if (b <= 3 && u < 0 && (h == 0 || h == 18 || h == 36)) fill(out, y + 1, y + 5, AIR);
            } else if (r <= 14 && a % 5 <= 1 && b > 3) {
                fill(out, y + 1, y + 6, (wear + h & 3) == 0 ? SPRUCE_PLANKS : BOOKSHELF);
            }
            set(out, y + 8, rib && r == 16 ? OCHRE_FROGLIGHT : DEEPSLATE_TILES);
            set(out, y + 9, r >= 18 ? WEATHERED_COPPER : STONE_BRICKS);
        }
        if (u == -16 && v == -1) fill(out, top + 1, top + height - 8, POLISHED_BASALT);
        if (u == -16 && v == 0) fill(out, top + 1, top + height - 8, LADDER_SOUTH);
        int roof = top + height + (20 - r) / 3;
        fill(out, top + height + 1, roof + 1, CYAN_TERRACOTTA);
        set(out, roof + 2, r == 20 ? IRON_BARS : SNOW);
    }

    private static void roadside(Material[] out, int a, int depth, int top, long wear) {
        if (a > 91 || depth < 17 || depth > 53) return;
        int bay = a % 15;
        boolean pier = bay < 3 && (depth <= 21 || depth >= 49);
        if (pier) {
            fill(out, top + 1, top + 18, POLISHED_BASALT);
            if (depth == 17) fill(out, top + 4, top + 6, SEA_LANTERN);
        }
        if (a < 85) {
            fill(out, top + 18, top + 20, bay < 3 ? DEEPSLATE_TILES : GRAY_CONCRETE);
            if (depth == 17 || depth == 53) set(out, top + 21, IRON_BARS);
            else if ((wear & 3) != 0) set(out, top + 21, SNOW);
        }
        if (a >= 9 && a <= 82 && depth >= 26 && depth <= 46 && bay >= 5 && bay <= 11) {
            int stacks = 3 + (int) (wear & 7);
            fill(out, top + 1, top + stacks, TUFF);
            set(out, top + stacks + 1, SPRUCE_PLANKS);
        }
    }
}
