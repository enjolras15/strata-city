package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** An unmarked night shift canteen. The north window looks down into the boiler house. */
final class NightKitchen {
    private NightKitchen() {}

    static void draw(Material[] out, long seed, int x, int z, int y) {
        int a = Math.abs(x), n = -z;
        if (n < -8) return;
        long wear = hash(seed, x >> 2, z >> 2);
        fill(out, y + 1, y + 106, AIR);
        fill(out, y - 4, y, POLISHED_ANDESITE);
        if (a <= 58 && n >= 22 && n <= 60) {
            fill(out, y - 61, y, AIR);
            fill(out, y - 64, y - 62, DEEPSLATE_TILES);
            if (n == 22 || n == 60 || a == 58) {
                fill(out, y - 61, y, POLISHED_BASALT);
                set(out, y + 1, IRON_BARS);
                if (n == 22 && a < 15) set(out, y + 1, GLASS);
                if (n == 60 && a % 12 == 0) fill(out, y - 48, y - 2, SEA_LANTERN);
                return;
            }
            int dx = Math.abs(Math.floorMod(x + 11, 22) - 11);
            int dz = Math.abs(n - 44);
            int r = dx * dx + dz * dz;
            int head = y + 54 - a / 11 * 8;
            if (r <= 73) {
                fill(out, y - 61, head, r >= 50 ? CYAN_TERRACOTTA : AIR);
                if (r < 50) {
                    fill(out, y - 61, y - 17, DEEPSLATE_TILES);
                    set(out, y - 16, OCHRE_FROGLIGHT);
                } else {
                    for (int h = y - 53; h < head - 4; h += 12)
                        fill(out, h, h + 2, (wear & 3) == 0 ? EXPOSED_CUT_COPPER : POLISHED_BASALT);
                    fill(out, head - 2, head, POLISHED_BLACKSTONE);
                }
                if (dz >= 7 && (dx == 1 || dx == 2)) fill(out, y - 49, head - 6, OCHRE_FROGLIGHT);
            }
            if (n >= 28 && n <= 35) {
                if (n != 31 && n != 32)
                    fill(out, y - 7, y - 5, a % 9 == 0 ? DEEPSLATE_TILES : WEATHERED_COPPER);
                if (a % 11 == 0) fill(out, y - 61, y - 8, POLISHED_BASALT);
            }
            return;
        }
        if (n < 7 || n > 21 || a > 15) return;
        set(out, y, SPRUCE_PLANKS);
        int roof = y + 7 + (15 - a) / 6;
        fill(out, roof, roof + 1, BROWN_TERRACOTTA);
        if (a == 14 || a == 6) fill(out, y + 7, roof, POLISHED_BASALT);
        if (a == 14 || n == 21 || n == 9 && a > 3) {
            fill(out, y + 1, roof - 1, MUD_BRICKS);
            if (a % 7 != 0 && n == 21) fill(out, y + 1, y + 5, GLASS);
            if (a % 4 != 0 && n == 9) fill(out, y + 2, y + 4, GLASS);
            if (a == 14 && n % 6 == 0) fill(out, y + 2, y + 5, TINTED_GLASS);
        }
        if (n == 16 && a <= 10) {
            if (a == 0 || a == 8) {
                set(out, y + 1, x < 0 ? RATION_OVEN : x > 0 ? FLOUR_BIN : KNEADING_TABLE);
                fill(out, y + 5, roof - 1, CHAIN);
                set(out, y + 4, OCHRE_FROGLIGHT);
            } else if (a > 1 && a < 7) set(out, y + 1, EXPOSED_CUT_COPPER);
        }
        if (n == 19 && (a == 1 || a == 6 || a == 10)) set(out, y + 1, REST_SEAT);
        if (n == 8 && a == 4) fill(out, y + 2, y + 5, OCHRE_FROGLIGHT);
    }
}
