package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** The spare spans on the other side of the transverse streets. Their original load
 * and the surviving density vary by deck. Keep the shafts, well and street frontage free. */
final class ServiceBays {
    private ServiceBays() {}

    static void draw(Material[] out, long seed, int x, int z, int cx, int cz) {
        int u = Math.floorMod(x, 256) - 128, v = Math.floorMod(z, 256) - 186;
        if (Math.abs(u) > 65 || Math.abs(v) > 24) return;
        int px = x - u, pz = z - v;
        if (Math.abs(px - cx) > 400 || Math.abs(pz - cz) > 455) return;
        if (Math.abs(px - cx) < 230 && pz > cz + 120) return;
        for (int level = 1; level <= 7; level++) {
            long key = hash(seed ^ 0x301fd8L * level, px, pz);
            if ((key & 7) < 3 || level == 7 && (key & 8) == 0) continue;
            int y = PlateCity.deck(level - 1);
            // Each lot is accepted or rejected as a whole, including the seaward side.
            if (Math.abs(Math.floorMod(pz + ContinentalCity.REGION / 2, ContinentalCity.REGION)
                    - ContinentalCity.REGION / 2) + 630 >= ContinentalCity.halfWidth(level - 1)) continue;
            int dx = (key & 16) == 0 ? -u : u;
            int n = Math.floorMod(dx + 13, 26) - 13, a = Math.abs(n), b = Math.abs(v);
            long wear = hash(key, Math.floorDiv(dx + 13, 26), 0);
            int high = y + 28 + (int) (wear >>> 5 & 31);
            if ((wear & 7) == 0 && level != 1 && level != 3) continue;
            // Only replace the rooms at street height. Leave the underside of the next plate.
            fill(out, y + 1, y + 85, AIR);
            set(out, y, b > 21 ? STONE_BRICKS : POLISHED_ANDESITE);
            switch (level) {
                case 1 -> {
                    if (b < 19 && a <= 9) {
                        set(out, y - 1, n == 0 && v % 12 == 0 ? SEA_LANTERN : CYAN_TERRACOTTA);
                        set(out, y, WATER);
                    }
                    if (a == 10 && b <= 20) set(out, y + 1, STONE_BRICKS);
                    if (b == 17 && a < 12) set(out, y + 2, WEATHERED_COPPER);
                    if (b == 17 && a == 11) set(out, y + 1, POLISHED_BASALT);
                }
                case 2 -> {
                    if (a <= 4 && b <= 4) {
                        fill(out, y + 1, y + 6, POLISHED_BASALT);
                        if (a <= 2 && b <= 2) {
                            fill(out, y + 7, high, EXPOSED_CUT_COPPER);
                            for (int h = high - 16; h < high; h += 3) set(out, h, CYAN_TERRACOTTA);
                            if (a == 0 && b == 0) fill(out, high + 1, high + 8, IRON_BARS);
                        }
                        if (a == 0 && b == 4) fill(out, y + 2, y + 4, OCHRE_FROGLIGHT);
                    }
                }
                case 3 -> {
                    if (b <= 16 && b % 8 == 2) set(out, y + 1, RAIL_EAST);
                    if (a <= 1 && b == 19) fill(out, y + 1, y + 26, POLISHED_BASALT);
                    if (a <= 1 && b <= 19) {
                        fill(out, y + 23, y + 26, CYAN_TERRACOTTA);
                        if (b == 7 && n == 0) {
                            fill(out, y + 15, y + 22, CHAIN);
                            set(out, y + 14, OCHRE_FROGLIGHT);
                        }
                    }
                }
                case 4 -> {
                    if (a <= 10 && b <= 16) {
                        int floors = 3 + (int) (wear >>> 8 & 7);
                        for (int i = 0; i < floors; i++) {
                            int floor = y + 6 * i;
                            if (i > 1 && (wear & 1) == 0 && n + v > 14) continue;
                            if (a == 10 || b == 16) {
                                fill(out, floor + 1, floor + 5, a == 10 ? TUFF : MUD_BRICKS);
                                if (b == 16 && a >= 3 && a % 5 <= 2) fill(out, floor + 2, floor + 4, GLASS);
                                if (v == -16 && a <= 1 && i == 0) fill(out, floor + 1, floor + 3, AIR);
                            }
                            set(out, floor + 6, SPRUCE_PLANKS);
                            if (v == 14 && n == 6) set(out, floor + 1, REST_SEAT);
                            if (v == 13 && n == 6) set(out, floor + 1, SPRUCE_PLANKS);
                            if (v == 15 && n == -7) fill(out, floor + 1, floor + 6, LADDER_NORTH);
                        }
                    }
                }
                case 5 -> {
                    int r = n * n + v * v;
                    if (r <= 100) {
                        if (r >= 64) fill(out, y + 1, high, LIGHT_GRAY_CONCRETE);
                        if (b < 9 && r < 64) set(out, high, DEEPSLATE_TILES);
                        if (v < 0 && a <= 2) fill(out, y + 1, y + 5, AIR);
                        if (r <= 36) fill(out, high + 1, high + 3, BROWN_TERRACOTTA);
                        if (a <= 1 && b <= 1) fill(out, high + 4, high + 17, GRAY_CONCRETE);
                    }
                }
                case 6 -> {
                    if (a <= 2 && b <= 16) {
                        int cap = high + 18;
                        if (b >= 13) fill(out, y + 1, cap, POLISHED_BASALT);
                        if (n > 0 || (wear & 2) == 0 || b > 10)
                            fill(out, cap - 5 - b / 2, cap, CYAN_TERRACOTTA);
                        if (b == 12 && n == 0) fill(out, y + 2, y + 27, IRON_BARS);
                    }
                }
                case 7 -> {
                    if (a <= 3 && b <= 3) {
                        fill(out, y + 1, y + 3, DEEPSLATE_TILES);
                        if (a <= 1 && b <= 1) fill(out, y + 4, y + 12, GRAY_CONCRETE);
                        if (n == 0 && v == -1) set(out, y + 10, OCHRE_FROGLIGHT);
                    }
                }
            }
        }
    }
}
