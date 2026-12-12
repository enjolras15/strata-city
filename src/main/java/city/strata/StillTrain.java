package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A17. The passenger moves through a stationary train, from the platform
 * through daylight over the plant to a cab deep in the tunnel. */
final class StillTrain {
    private static final int TRACK = 29;

    private StillTrain() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        if (Math.abs(z) <= 5) return;
        long wear = hash(seed, x >> 2, z >> 2);
        if (z < 0) {
            if (z < -9 && (wear & 7) < 6) set(out, top + 1, SNOW);
            return;
        }
        int offset = Math.abs(z - TRACK);
        if (offset <= 7) {
            Material sleeper = x % 3 == 0 ? BROWN_TERRACOTTA : DEEPSLATE_TILES;
            set(out, top, offset == 4 ? IRON_BLOCK : sleeper);
        }
        if (x >= -68 && x <= 18 && z <= 38) station(out, x, z, top, wear);
        if (x >= 70 && offset <= 12) tunnel(out, x, offset, top);
        if (x >= -80 && x <= 104 && offset <= 6) carriage(out, x, z, top);
        if (z >= 40 && x >= 12 && x <= 95) plant(out, seed, x, z, top);
    }

    private static void station(Material[] out, int x, int z, int top, long wear) {
        int span = Math.floorMod(x, 12);
        int edge = Math.abs(z - 22);
        int roof = top + 22 - edge / 3;
        boolean rib = span <= 1;
        boolean entry = Math.abs(x) <= 4;
        if (z <= 22) {
            Material tile = (wear & 15) == 0 ? CRACKED_STONE_BRICKS : SMOOTH_STONE;
            if (z == 21 || Math.abs(x) == 3) tile = x % 3 == 0 ? WHITE_TERRACOTTA : EXPOSED_CUT_COPPER;
            set(out, top, tile);
        }
        fill(out, roof - 1, roof, rib ? POLISHED_BASALT : GRAY_CONCRETE);
        if (edge == 16 || (x == -68 || x == 18) && z < 21) {
            fill(out, top + 1, roof, rib ? POLISHED_BASALT : CYAN_TERRACOTTA);
            if (!rib && edge == 16) fill(out, top + 12, top + 14, TINTED_GLASS);
            if (z == 6 && entry) {
                fill(out, top + 1, top + 7, AIR);
                set(out, top + 8, Math.abs(x) <= 2 ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
            }
        }
        if (rib) {
            int heel = top + 10 + (16 - edge) / 2;
            fill(out, heel, heel + 1, POLISHED_BASALT);
            if (edge % 4 == 0) fill(out, heel + 1, roof - 1, POLISHED_BASALT);
            if (z == 17 && !entry) {
                fill(out, top + 1, heel - 1, POLISHED_BASALT);
                set(out, top + 6, OCHRE_FROGLIGHT);
            }
        }
        if (z == 13 && span > 2 && span < 8) set(out, roof - 2, SEA_LANTERN);
        if (z == 8 && !entry && span >= 3 && span <= 9) {
            set(out, top + 1, span == 6 ? REST_SEAT : SPRUCE_PLANKS);
        }
        // Old route diagram in the alcove and a clock visible above the approach.
        if (z == 7 && x >= -23 && x <= -8) {
            fill(out, top + 3, top + 8, POLISHED_BASALT);
            if (x > -23 && x < -8) {
                int line = top + (x < -15 ? 5 : 6);
                fill(out, top + 4, top + 7, LIGHT_GRAY_CONCRETE);
                set(out, line, x % 4 == 0 ? OCHRE_FROGLIGHT : WEATHERED_COPPER);
                if (x == -15) set(out, top + 5, WEATHERED_COPPER);
            }
        }
        if (z <= 10 && Math.abs(x + 20) <= 9) {
            fill(out, roof, top + 35, POLISHED_BASALT);
            if (z == 6) {
                int dx = x + 20;
                for (int y = -8; y <= 8; y++) {
                    int r = dx * dx + y * y;
                    if (r > 64) continue;
                    boolean hand = dx == 0 && y >= 0 && y <= 6 || y == -dx && dx >= 0 && dx <= 4;
                    Material face = r >= 50 ? WEATHERED_COPPER : hand ? DEEPSLATE_TILES : WHITE_TERRACOTTA;
                    set(out, top + 26 + y, r == 36 && !hand ? OCHRE_FROGLIGHT : face);
                }
            }
        }
    }

    private static void carriage(Material[] out, int x, int z, int top) {
        int side = Math.abs(z - TRACK);
        int bay = Math.floorMod(x + 14, 28);
        boolean coupling = bay == 0 && x < 98;
        boolean door = z == TRACK - 6 && Math.abs(x) <= 4;
        boolean cab = x >= 96;
        int roof = top + (side >= 5 ? 7 : 8);
        if (coupling && side >= 5) return;
        set(out, top, side == 3 ? POLISHED_BASALT : SMOOTH_STONE);
        fill(out, roof - 1, roof, coupling ? DEEPSLATE_TILES : GRAY_CONCRETE);
        if (side == 2 && bay >= 5 && bay <= 21) {
            set(out, roof - 1, x < 70 && bay % 9 <= 2 ? SEA_LANTERN : IRON_BLOCK);
        }
        if (side == 6 || x == -80 || x == 104) {
            fill(out, top + 1, top + 5, CYAN_TERRACOTTA);
            set(out, top + 1, POLISHED_BASALT);
            set(out, top + 5, WEATHERED_COPPER);
            if (door) {
                fill(out, top + 1, top + 4, AIR);
                set(out, top + 5, OCHRE_FROGLIGHT);
            } else if (x == -80 || x == 104) {
                if (side <= 4) fill(out, top + 2, top + 4, GLASS);
                if (side == 5) set(out, top + 2, SEA_LANTERN);
            } else if (bay > 2 && bay < 26 && bay != 14) {
                fill(out, top + 2, top + 4, GLASS);
            }
        }
        if (coupling) {
            if (side == 4) fill(out, top + 1, roof, DEEPSLATE_TILES);
            fill(out, top + 6, roof, DEEPSLATE_TILES);
        }
        if (side == 5 && !cab && bay == 2) fill(out, top + 1, top + 5, IRON_BARS);
        if (side == 5 && !cab && bay >= 5 && bay <= 9) {
            set(out, top + 1, bay == 7 ? REST_SEAT : SPRUCE_PLANKS);
        }
        if (x == 98 && side <= 3) {
            set(out, top + 1, side == 0 ? SIGNAL_TRAIN : POLISHED_BASALT);
            if (side == 3) set(out, top + 2, EXPOSED_CUT_COPPER);
        }
    }

    private static void tunnel(Material[] out, int x, int offset, int top) {
        boolean ring = (x - 70) % 9 <= 1;
        Material lining = ring ? POLISHED_BASALT : DEEPSLATE_TILES;
        int arch = top + 18 - offset * offset / 18;
        fill(out, arch, top + 21, lining);
        if (offset >= (ring ? 10 : 11) || x == 120) fill(out, top + 1, arch, lining);
        if (offset == 8 && ring) set(out, top + 1, EXPOSED_CUT_COPPER);
        if (offset == 4 && x == 116) {
            fill(out, top + 1, top + 3, POLISHED_BASALT);
            set(out, top + 4, OCHRE_FROGLIGHT);
        }
    }

    private static void plant(Material[] out, long seed, int x, int z, int top) {
        int vessel = (x - 12) / 28;
        int dx = (x - 12) % 28 - 14;
        int dz = z - 54;
        int radius = dx * dx + dz * dz;
        int cap = top + 25 + (int) (hash(seed, vessel, 54) & 31);
        if (radius <= 100) {
            fill(out, top + 1, cap, vessel == 1 ? CYAN_TERRACOTTA : GRAY_CONCRETE);
            for (int y = top + 5; y < cap; y += 9) set(out, y, WEATHERED_COPPER);
            if (radius <= 64) fill(out, cap + 1, cap + 2, POLISHED_BASALT);
            if (radius <= 16) {
                fill(out, cap + 3, cap + 23, TUFF);
                fill(out, cap + 22, cap + 24, EXPOSED_CUT_COPPER);
            }
        }
        if (z >= 42 && z <= 44 && x >= 21 && x <= 87) {
            int main = top + 9;
            fill(out, main, main + 2, POLISHED_BASALT);
            if (Math.abs(dx) == 5) fill(out, top + 1, main + 3, EXPOSED_CUT_COPPER);
            if (dx == 0 && z == 42) set(out, main - 1, OCHRE_FROGLIGHT);
        }
        if (dx == 0 && z >= 43 && z <= 46) fill(out, top + 2, top + 10, WEATHERED_COPPER);
    }
}
