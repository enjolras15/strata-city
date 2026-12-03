package city.strata.legacy;

import city.strata.Material;
import static city.strata.Material.*;

/** Architecture in 32-block lots, with continuous streets along their edges. */
final class Skyline {
    private Skyline() {}

    static void decorate(long seed, int x, int z, int level, int floor, Material[] out) {
        int u = Math.floorMod(x, 32);
        int v = Math.floorMod(z, 32);
        int lotX = Math.floorDiv(x, 32);
        int lotZ = Math.floorDiv(z, 32);
        long lot = hash(seed, lotX, lotZ, level);
        long ward = hash(seed, lotX >> 2, lotZ >> 2, level);
        int base = floor + 64;
        int edge = Math.min(Math.min(u, 32 - u), Math.min(v, 32 - v));
        if (edge <= 3) {
            boolean seam = (x % 8 == 0 && v >= 4 && v <= 28)
                    || (z % 8 == 0 && u >= 4 && u <= 28);
            out[base] = edge == 3 ? SMOOTH_STONE : seam ? STONE_BRICKS : POLISHED_ANDESITE;
            return;
        }
        // Rotate complete lots, keeping roads aligned between districts.
        switch ((int) lot & 3) {
            case 1 -> { int t = u; u = 31 - v; v = t; }
            case 2 -> { u = 31 - u; v = 31 - v; }
            case 3 -> { int t = u; u = v; v = 31 - t; }
            default -> {}
        }
        if (u == 4 && v == 7) {
            post(out, base + 1, base + 4, IRON_BARS);
            out[base + 5] = SEA_LANTERN;
            out[base + 6] = GRAY_CONCRETE;
        }

        Material shell = switch ((int)(lot >>> 8) & 3) {
            case 0 -> CYAN_TERRACOTTA;
            case 1 -> POLISHED_ANDESITE;
            case 2 -> LIGHT_GRAY_CONCRETE;
            default -> STONE_BRICKS;
        };
        int kind = (int)(lot >>> 12) & 15;
        boolean industrial = (ward & 3) == 0;
        if (kind < (industrial ? 3 : 7)) {
            int floors = 4 + (int)(lot >>> 20 & 7);
            int inset = (int)(lot >>> 24 & 3);
            tower(out, base, u, v, 6 + inset, 26, 6, 24, floors, shell, lot);
            // Projecting conduit against the rear facade, with expansion collars.
            if (u == 11 + inset && v == 25) {
                for (int h = 2; h < floors * 4; h++) {
                    out[base + h] = h % 7 == 0 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER;
                }
            }
        } else if (kind < (industrial ? 6 : 10)) {
            int floors = 4 + (int)(lot >>> 18 & 3);
            tower(out, base, u, v, 5, 13, 7, 25, floors + 1, shell, lot);
            tower(out, base, u, v, 18, 26, 7, 25, floors, CYAN_TERRACOTTA, lot >>> 4);
            // Glazed connecting gallery; both walls have openings at this floor.
            if (u >= 13 && u <= 18 && v >= 14 && v <= 17) {
                out[base + 12] = DEEPSLATE_TILES;
                for (int h = 13; h <= 15; h++) {
                    out[base + h] = v == 14 || v == 17 ? TINTED_GLASS : AIR;
                }
                out[base + 16] = SMOOTH_STONE;
            }
        } else if (kind < (industrial ? 10 : 13)) {
            tankFarm(out, base, u, v, lot);
        } else if (kind < 15) {
            works(out, base, u, v, shell, lot);
        } else {
            gantry(out, base, u, v, lot);
        }
    }

    private static long hash(long seed, int x, int z, int level) {
        long bits = seed ^ (x * 0x9e3779b97f4a7c15L)
                ^ (z * 0xc2b2ae3d27d4eb4fL) ^ (level * 0x165667b19e3779f9L);
        bits = (bits ^ (bits >>> 30)) * 0xbf58476d1ce4e5b9L;
        bits = (bits ^ (bits >>> 27)) * 0x94d049bb133111ebL;
        return bits ^ (bits >>> 31);
    }

    private static void post(Material[] out, int first, int last, Material material) {
        java.util.Arrays.fill(out, first, last + 1, material);
    }

    private static void tower(Material[] out, int base, int u, int v, int west, int east,
                              int north, int south, int storeys, Material shell, long lot) {
        if (u < west || u > east || v < north || v > south) return;
        int height = storeys * 4;
        boolean side = u == west || u == east;
        boolean wall = side || v == north || v == south;
        int facade = side ? v - north : u - west;
        int middle = (west + east) / 2;
        int stairX = u - west - 2;
        int stairZ = v - north - 2;
        boolean stairwell = stairX >= 0 && stairX < 4 && stairZ >= 0 && stairZ < 4;
        if (wall) {
            boolean column = facade % 5 == 0 || (side && (v == north || v == south));
            for (int h = 1; h <= height; h++) {
                boolean door = v == north && Math.abs(u - middle) <= 1 && h < 4;
                if (door) continue;
                if (h % 4 == 0) out[base + h] = h % 12 == 0 ? GRAY_CONCRETE : SMOOTH_STONE;
                else if (column || h % 4 == 1) out[base + h] = shell;
                else if (((lot >>> (facade & 31)) + h * 7 + facade) % 41 != 0) {
                    out[base + h] = TINTED_GLASS;
                }
            }
            out[base + height + 1] = shell;
        } else if (stairwell) {
            // Twelve steps per turn, twelve blocks of headroom one revolution above.
            int step = stairZ == 0 ? stairX : stairX == 3 ? 3 + stairZ
                    : stairZ == 3 ? 9 - stairX : stairX == 0 ? 12 - stairZ : -1;
            if (step >= 0) {
                for (int h = step; h <= height; h += 12) out[base + h] = SMOOTH_STONE;
            }
        } else {
            for (int h = 4; h <= height; h += 4) {
                boolean fixture = u == middle && v == south - 3;
                out[base + h] = fixture ? SEA_LANTERN : POLISHED_ANDESITE;
            }
        }
        if (u >= east - 4 && u <= east - 1 && v >= south - 5 && v <= south - 2) {
            post(out, base + height + 1, base + height + 3, GRAY_CONCRETE);
            out[base + height + 4] = IRON_BARS;
        }
        if (u == east - 2 && v == south - 3 && (lot & 4) != 0) {
            post(out, base + height + 5, base + height + 8, IRON_BARS);
        }
    }

    private static void tankFarm(Material[] out, int base, int u, int v, long lot) {
        int height = 12 + (int)(lot >>> 25 & 7);
        tank(out, base, u - 11, v - 12, 5, height, WEATHERED_COPPER);
        tank(out, base, u - 21, v - 22, 5, height + 4, CYAN_TERRACOTTA);
        // Raised steam main with an elbow into the second vessel.
        if ((v == 12 && u >= 15 && u <= 21) || (u == 21 && v >= 12 && v <= 18)) {
            out[base + 6] = (u + v) % 4 == 0 ? EXPOSED_CUT_COPPER : IRON_BLOCK;
            if ((u + v) % 6 == 0) post(out, base + 1, base + 5, IRON_BARS);
        }
        if (u >= 6 && u <= 13 && v >= 23 && v <= 26) {
            boolean wall = u == 6 || u == 13 || v == 23 || v == 26;
            if (wall && !(u == 9 && v == 23)) post(out, base + 1, base + 3, STONE_BRICKS);
            out[base + 4] = EXPOSED_CUT_COPPER;
        }
    }

    private static void tank(Material[] out, int base, int dx, int dz, int radius, int height,
                             Material shell) {
        int distance = dx * dx + dz * dz;
        if (distance > (radius + 1) * (radius + 1)) return;
        int rim = radius * radius;
        if (distance > rim) {
            if (distance <= rim + radius + 1) {
                out[base + 3] = GRAY_CONCRETE;
                out[base + height - 1] = WEATHERED_COPPER;
            }
            return;
        }
        if (distance >= (radius - 1) * (radius - 1)) {
            post(out, base + 1, base + height, shell);
            for (int h = 3; h < height; h += 5) out[base + h] = EXPOSED_CUT_COPPER;
        }
        out[base + height] = shell;
        if (distance <= (radius - 1) * (radius - 1)) out[base + height + 1] = shell;
        if (distance <= 4) out[base + height + 2] = GRAY_CONCRETE;
        if (distance == 0) post(out, base + height + 3, base + height + 4, IRON_BARS);
    }

    private static void works(Material[] out, int base, int u, int v, Material shell, long lot) {
        if (u >= 6 && u <= 25 && v >= 6 && v <= 19) {
            int saw = (u - 6) % 5;
            int roof = 9 + saw / 2;
            boolean wall = u == 6 || u == 25 || v == 6 || v == 19;
            boolean door = v == 6 && u >= 13 && u <= 17;
            if (wall) {
                for (int h = 1; h < roof; h++) {
                    if (door && h < 5) continue;
                    out[base + h] = h >= 5 && h <= 7 && (u + v) % 4 != 0 ? TINTED_GLASS : shell;
                }
            }
            out[base + roof] = saw == 4 ? TINTED_GLASS : WEATHERED_COPPER;
            if (saw == 4) out[base + roof - 1] = TINTED_GLASS;
            if (u == 15 && v == 12) out[base + roof] = SEA_LANTERN;
        }
        for (int stack = 0; stack < 2; stack++) {
            int dx = u - (9 + stack * 11);
            int dz = v - 24;
            int d = dx * dx + dz * dz;
            if (d > 5) continue;
            int top = 20 + (int)(lot >>> 18 & 7) + stack * 5;
            if (d > 0) {
                post(out, base + 1, base + top, CYAN_TERRACOTTA);
                for (int h = 6; h <= top; h += 7) out[base + h] = EXPOSED_CUT_COPPER;
                out[base + top] = DEEPSLATE_TILES;
            }
        }
        if (v >= 19 && v <= 23 && (u == 9 || u == 20)) out[base + 5] = IRON_BLOCK;
    }

    private static void gantry(Material[] out, int base, int u, int v, long lot) {
        int top = 26 + (int)(lot >>> 21 & 7);
        if (u >= 8 && u <= 14 && v >= 10 && v <= 16) {
            boolean edgeX = u == 8 || u == 14;
            boolean edgeZ = v == 10 || v == 16;
            if (edgeX && edgeZ) post(out, base + 1, base + top, GRAY_CONCRETE);
            else if (edgeX || edgeZ) {
                int along = edgeX ? v - 10 : u - 8;
                for (int h = 1; h <= top; h++) {
                    if (h % 6 == 0 || h % 6 == along || h % 6 == 6 - along) {
                        out[base + h] = IRON_BARS;
                    }
                }
            }
            out[base + top] = POLISHED_ANDESITE;
        }
        if (u >= 6 && u <= 26 && v >= 12 && v <= 14) {
            out[base + top + 1] = EXPOSED_CUT_COPPER;
            if (v != 13) {
                out[base + top + 3] = GRAY_CONCRETE;
                if (u % 2 == 0) out[base + top + 2] = IRON_BARS;
            }
            if (u == 24 && v == 13) {
                post(out, base + top - 7, base + top, CHAIN);
                out[base + top - 8] = IRON_BLOCK;
            }
        }
        if (u >= 18 && u <= 25 && v >= 18 && v <= 24) {
            int pile = 1 + ((u / 3 + v / 3) % 3);
            post(out, base + 1, base + pile, (u / 3) % 2 == 0 ? SPRUCE_PLANKS : EXPOSED_CUT_COPPER);
        }
    }
}
