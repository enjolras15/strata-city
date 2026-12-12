package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Street depth increases northward. Both the chairs and the drawer fronts face north. */
final class QuietCourts {
    private QuietCourts() {}

    static void draw(Material[] out, long seed, int level, int x, int z, int top) {
        if (level == 4) apartments(out, seed, x, z, top);
        if (level == 7) memorial(out, seed, x, z, top);
    }

    // A07. A pair of tenements and two taller wings share a water supply.
    // Several storeys are habitable. Most of the doors along each gallery are locked.
    private static void apartments(Material[] out, long seed, int x, int z, int top) {
        int a = Math.abs(x);
        long wear = hash(seed, x >> 2, z >> 2);
        if (a == 4 || a == 49 || z == 43) set(out, top, STONE_BRICKS);
        else if ((wear & 15) == 0) set(out, top, CRACKED_STONE_BRICKS);
        if (z >= 13 && z <= 34) {
            if (a <= 45) block(out, seed, x, z - 13, top, 45, 0);
            else if (a >= 53) {
                int wing = Integer.signum(x);
                block(out, seed, x - wing * 72, z - 13, top, 16, wing);
            } else if (z >= 15 && z <= 18) {
                for (int h = 16; h <= 32; h += 16) {
                    fill(out, top + h - 1, top + h, POLISHED_BASALT);
                    if (z == 15 || z == 18) set(out, top + h + 1, IRON_BARS);
                }
            }
        } else if (a <= 45 && z >= 54 && z <= 75) {
            block(out, seed, x, z - 54, top, 45, 2);
        } else if (a >= 53 && z >= 40) {
            cistern(out, seed, a - 70, z - 57, top, Integer.signum(x));
        }
        // Exposed header runs across the service yard into the occupied side of the block.
        if (z == 45 && a <= 70) {
            set(out, top + 8, a % 7 == 0 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER);
            if (a % 13 == 10) fill(out, top + 1, top + 7, POLISHED_BASALT);
        }
        if (x == 6 && z >= 25 && z <= 45) {
            set(out, top + 8, WEATHERED_COPPER);
            if (z == 25) fill(out, top + 1, top + 8, WEATHERED_COPPER);
        }
        if (a == 5 && z >= 8 && z <= 12) {
            if (z == 8) fill(out, top + 1, top + 6, POLISHED_BASALT);
            set(out, top + 7, EXPOSED_CUT_COPPER);
        }
        if (a < 5 && z >= 8 && z <= 12) {
            set(out, top + 7, z == 8 && a < 3 ? OCHRE_FROGLIGHT : DEEPSLATE_TILES);
        }
    }

    private static void block(Material[] out, long seed, int x, int v, int top, int half, int wing) {
        int a = Math.abs(x);
        int count = (half == 45 ? 5 : 9) + (int) (hash(seed, wing, 231) & 3);
        int roof = top + 8 * count;
        int flat = Math.floorDiv(x + 6, 13), u = x - flat * 13;
        boolean arcade = half == 45 && Math.abs(a - 26) <= 3;
        for (int i = 0; i < count; i++) {
            int y = top + i * 8;
            long lot = hash(seed ^ wing, flat, i + 603);
            boolean home = wing == 0 && i == 0 && flat == 0;
            boolean open = home || (lot & 3) == 0 || i == 0 && flat == 1;
            set(out, y, v <= 7 ? POLISHED_ANDESITE : SPRUCE_PLANKS);
            set(out, y + 7, v == 0 || v == 21 ? CYAN_TERRACOTTA : GRAY_CONCRETE);
            if (i == 0 && arcade) {
                if (v == 7 || v == 20) set(out, y + 7, a == 26 ? OCHRE_FROGLIGHT : POLISHED_BASALT);
                continue;
            }
            if (v == 0 || v == 21) {
                boolean back = v == 21;
                boolean gate = !back && i == 0 && a <= 3;
                if (!gate) {
                    fill(out, y + 1, y + 6, Math.abs(u) == 6 ? POLISHED_BASALT : LIGHT_GRAY_CONCRETE);
                    if (Math.abs(u) <= 4 && (back || u != 0)) {
                        fill(out, y + 2, y + (back ? 5 : 4), open ? GLASS : TINTED_GLASS);
                        set(out, y + 1, WEATHERED_COPPER);
                    }
                }
            } else if (a == half) {
                if (v < 2 || v > 5) fill(out, y + 1, y + 6, POLISHED_BASALT);
                else if (i > 0 && i != 2 && i != 4) set(out, y + 1, IRON_BARS);
            } else if (v < 7) {
                if (v == 2 && Math.abs(u) == 6) fill(out, y + 1, y + 6, POLISHED_BASALT);
                if (v == 5) set(out, y + 6, u == 0 && open ? OCHRE_FROGLIGHT : POLISHED_BLACKSTONE);
            } else if (v == 7) {
                fill(out, y + 1, y + 6, STONE_BRICKS);
                if (Math.abs(u) <= 1) {
                    fill(out, y + 1, y + 4, open ? AIR : BROWN_TERRACOTTA);
                    if (u == 0) set(out, y + 5, open ? OCHRE_FROGLIGHT : WEATHERED_COPPER);
                }
            } else if (Math.abs(u) == 6) {
                fill(out, y + 1, y + 6, MUD_BRICKS);
            } else if (open) {
                if (v == 17 && Math.abs(u) == 2 && (home || (lot & 16) == 0))
                    set(out, y + 1, REST_SEAT);
                if (v == 14 && u == 0 && (home || (lot & 32) == 0)) {
                    fill(out, y + 6, y + 7, CHAIN);
                    set(out, y + 5, OCHRE_FROGLIGHT);
                }
                if (u == -5 && v >= 10 && v <= 13)
                    fill(out, y + 1, y + (v == 10 ? 3 : 1), v == 10 ? BOOKSHELF : SPRUCE_PLANKS);
                if (u == 4 && v == 12 && !home) set(out, y + 1, CAULDRON);
            }
            // A single recessed source can be collected without spilling over
            // the wooden floor, even if the player replaces the water later.
            if (home && Math.abs(v - 12) <= 1 && Math.abs(u - 4) <= 1) {
                set(out, y, STONE_BRICKS);
                if (v == 12 && u == 5) fill(out, y + 1, y + 3, WEATHERED_COPPER);
                if (v == 12 && u == 4) {
                    set(out, y - 1, DEEPSLATE_TILES);
                    set(out, y, WATER);
                    set(out, y + 3, EXPOSED_CUT_COPPER);
                }
            }
        }
        set(out, roof, v % 7 == 0 ? STONE_BRICKS : GRAY_CONCRETE);
        if (v == 0 || v == 21 || a == half) set(out, roof + 1, IRON_BARS);
        if (a == half - 1 && v == 6) fill(out, top + 1, roof, POLISHED_BASALT);
        if (a == half - 1 && v == 5) fill(out, top + 1, roof, LADDER_SOUTH);
    }

    private static void cistern(Material[] out, long seed, int x, int z, int top, int side) {
        int r = x * x + z * z;
        if (r > 196) return;
        int crown = top + 32 + (int) (hash(seed, side, 57) & 15);
        if (r >= 121) {
            fill(out, top + 1, crown, CYAN_TERRACOTTA);
            for (int y = top + 5; y < crown; y += 8) set(out, y, WEATHERED_COPPER);
        }
        fill(out, crown, crown + 1, POLISHED_BASALT);
        if (r < 25) fill(out, crown + 2, crown + 4, EXPOSED_CUT_COPPER);
        if (r == 0) fill(out, crown + 5, crown + 13, IRON_BARS);
    }

    // A13. Six rows of masonry interrupted by wide aisles. The drawer faces
    // are only legible from the far side of each low wall.
    private static void memorial(Material[] out, long seed, int x, int z, int top) {
        int a = Math.abs(x);
        int row = Math.floorDiv(z - 20, 9);
        int depth = Math.floorMod(z - 20, 9);
        if (a == 5 || a == 41 || depth == 4) set(out, top, SMOOTH_STONE);
        if (a == 5 && depth == 4) set(out, top, SEA_LANTERN);
        if (a >= 8 && a <= 84 && z <= 18) lookout(out, a, z, top);
        if (row >= 0 && row < 6 && depth <= 2 && (a >= 7 && a <= 36 || a >= 46 && a <= 81)) {
            long bay = hash(seed, Math.floorDiv(x, 8), row);
            boolean chipped = (bay & 7) == 0 && a >= 14;
            int high = chipped ? 1 + (a % 8) / 3 : 3;
            boolean end = a == 7 || a == 36 || a == 46 || a == 81;
            fill(out, top + 1, top + high, depth == 2 && !end ? DRAWER_CLOSED : CYAN_TERRACOTTA);
            set(out, top + high + 1, chipped ? CRACKED_STONE_BRICKS : SMOOTH_STONE_SLAB);
            if (depth == 2 && !end && high >= 2) {
                if (x == 11 && row == 0 || row > 0 && a % 8 == 3 && (bay & 31) == 7)
                    set(out, top + 2, DRAWER_OPENABLE);
            }
        }
        // A much smaller companion to the face in the lamp hall. Blank space
        // on either side lets the last two rows be seen from the approach.
        if (a <= 3 && Math.abs(z - 67) <= 2) {
            set(out, top + 1, POLISHED_BASALT);
            if (a <= 2 && Math.abs(z - 67) <= 1) {
                fill(out, top + 2, top + 3, POLISHED_ANDESITE);
                fill(out, top + 4, top + 7, LIGHT_GRAY_CONCRETE);
                if (a < 2) set(out, top + 8, LIGHT_GRAY_CONCRETE);
                if (z == 66 && a == 1) {
                    set(out, top + 6, POLISHED_BLACKSTONE);
                    set(out, top + 5, WEATHERED_COPPER);
                }
                if (z == 66 && a == 0) set(out, top + 4, POLISHED_BLACKSTONE);
            }
        }
    }

    private static void lookout(Material[] out, int a, int z, int top) {
        if (z <= 11) {
            fill(out, top + 6, top + 7, DEEPSLATE_TILES);
            if (a % 12 < 2 && (z == 7 || z == 10)) fill(out, top + 1, top + 5, POLISHED_BASALT);
            if (z == 6 || a == 8 || a == 84 || z == 11 && Math.abs(a - 41) > 2)
                set(out, top + 8, IRON_BARS);
        } else if (Math.abs(a - 41) <= 3) {
            int h = top + 19 - z;
            fill(out, top + 1, h - 1, POLISHED_ANDESITE);
            set(out, h, STONE_BRICK_STAIRS_SOUTH);
            if (Math.abs(a - 41) == 3) set(out, h + 1, IRON_BARS);
        }
    }
}
