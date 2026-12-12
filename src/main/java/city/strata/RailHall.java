package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** An old freight interchange on the third plate. The south doors admit a thin band
 * of light into a much deeper service bay. v decreases towards the open street. */
final class RailHall {
    private RailHall() {}

    static void draw(Material[] out, long seed, int x, int v, int y) {
        int a = Math.abs(x);
        long wear = hash(seed, x >> 2, v >> 2);
        if (a >= 80 || v >= 74) {
            fill(out, y + 1, y + 51, (a % 12 < 2 || v % 8 < 2) ? POLISHED_BASALT : CYAN_TERRACOTTA);
            if (v == 74 && a % 12 < 3) fill(out, y + 8, y + 28, TINTED_GLASS);
            return;
        }
        // A maintenance shed inside the hall, with two warm lights and space to turn a vehicle.
        if (a <= 12 && v >= 28) {
            set(out, y, a == 9 || v % 9 == 0 ? STONE_BRICKS : POLISHED_ANDESITE);
            fill(out, y + 10, y + 11, DEEPSLATE_TILES);
            if (a >= 11 || v == 28 && a > 6) {
                fill(out, y + 1, y + 9, (v % 6 < 2 || v == 28) ? POLISHED_BASALT : GRAY_CONCRETE);
                if (v > 28 && v % 6 >= 2) fill(out, y + 3, y + 6, GLASS);
                if (v >= 37 && v <= 41) fill(out, y + 1, y + 6, AIR);
            }
            if (v == 28) fill(out, y + 7, y + 9, x % 4 == 0 ? WEATHERED_COPPER : POLISHED_BASALT);
            if (v >= 34 && v <= 50 && (x == 2 || x == 8)) set(out, y, EXPOSED_CUT_COPPER);
            if (a == 6 && (v == 29 || v == 43 || v == 61)) {
                fill(out, y + 6, y + 9, CHAIN);
                set(out, y + 5, OCHRE_FROGLIGHT);
                set(out, y + 4, IRON_TRAPDOOR);
            }
            if (x >= -9 && x <= -6 && v == 45) set(out, y + 1, SPRUCE_PLANKS);
            if (x == -7 && v == 47) set(out, y + 1, REST_SEAT);
            if (x == -8 && v >= 52 && v <= 57) fill(out, y + 1, y + (v <= 54 ? 3 : 1), MUD_BRICKS);
        }
        if (a == 3 && v >= 6 && v <= 65) {
            set(out, y, v % 12 <= 1 ? OCHRE_FROGLIGHT : WHITE_TERRACOTTA);
        }
        if (v == 20 && x == 0) set(out, y, WAY_SOUTH);

        // The old roof follows the span. One rib in the west shed has lost its skin.
        int bay = (a + 12) % 26, crown = y + 48 - a / 5;
        if (!(x < -25 && v > 31 && v < 57 && bay > 5 && (wear & 7) < 6)) {
            fill(out, crown, crown + 2, v % 12 < 3 ? TINTED_GLASS : DEEPSLATE_TILES);
        }
        if (bay < 3) {
            fill(out, y + 28, y + 30, POLISHED_BASALT);
            fill(out, crown - 1, crown, WEATHERED_COPPER);
            int strut = Math.min(crown - 3, y + 30 + Math.abs(v % 16 - 8) * 2);
            fill(out, strut, strut + 2, POLISHED_BASALT);
            if (v % 8 == 0) fill(out, y + 30, crown, POLISHED_BASALT);
            if (v < 11 || v > 68 || v > 33 && v < 38) {
                fill(out, y + 1, y + 29, POLISHED_BASALT);
                fill(out, y + 6, y + 7, WEATHERED_COPPER);
                if (bay == 1) fill(out, y + 10, y + 20, SEA_LANTERN);
            }
        }
        if (a > 18 && a <= 75) {
            // Parallel abandoned tracks terminate at a pair of buffers by the platform.
            int track = Math.floorMod(a - 19, 13);
            if (track <= 6) {
                set(out, y, v % 3 == 0 ? SPRUCE_PLANKS : DEEPSLATE_TILES);
                if (track == 1 || track == 5) set(out, y, IRON_BLOCK);
                if (v >= 68 && track > 0 && track < 6)
                    fill(out, y + 1, y + 2, EXPOSED_CUT_COPPER);
                if (a > 46 && v >= 17 && v <= 62 && v % 16 != 0) {
                    fill(out, y + 2, y + 6, track == 0 || track == 6 ? BROWN_TERRACOTTA : AIR);
                    set(out, y + 1, DEEPSLATE_TILES);
                    set(out, y + 7, WEATHERED_COPPER);
                    if (v % 16 < 3) fill(out, y + 2, y + 6, POLISHED_BASALT);
                }
            }
        }
    }
}
