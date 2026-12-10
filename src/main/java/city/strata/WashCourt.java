package city.strata;

import static city.strata.City.fill;
import static city.strata.City.set;
import static city.strata.Material.*;

/** One former apartment lot opens onto the avenue. Its surviving supply pipe still fills the wash trough. */
final class WashCourt {
    private WashCourt() {}

    static boolean draw(Material[] out, long districtSeed, int x, int z, int level, int floor) {
        int u = Math.abs(x);
        if (u < 5 || u > 28 || z < 58 || z >= 116) return false;
        long lot = City.hash(districtSeed, level, 172);
        if (level != 7 && (lot & 3) != 0) return false;
        boolean east = (lot & 4) == 0;
        if ((x > 0) != east) return false;
        int v = z - ((lot & 8) == 0 ? 58 : 87);
        if (v < 0 || v >= 29) return false;

        // The cut-down wing shares its pavement with the street; only the back half is roofed.
        set(out, floor, v % 7 == 0 ? TUFF : POLISHED_ANDESITE);
        if (u < 7 || u > 25 || v < 2 || v > 25) return true;
        boolean back = v >= 14;
        boolean wall = u == 25 || v == 25 || v == 2 || back && u == 7 && (v < 17 || v > 20);
        if (wall) {
            int height = back || u == 25 ? 7 : u >= 19 ? 4 : 2;
            fill(out, floor + 1, floor + height, v == 2 && u <= 13 ? CRACKED_STONE_BRICKS : TUFF);
            if (v == 25 && u >= 11 && u <= 22 && u % 5 != 0) {
                fill(out, floor + 3, floor + 5, TINTED_GLASS);
            }
        }
        if (back && !(v <= 16 && u >= 19 && (lot & 16) != 0)) {
            set(out, floor + 7, v % 8 == 0 ? STONE_BRICKS : GRAY_CONCRETE);
        }
        if (u == 8 && (v == 14 || v == 24)) fill(out, floor + 1, floor + 6, POLISHED_BASALT);
        if (v == 21 && (u == 13 || u == 16)) set(out, floor + 1, REST_SEAT);
        if (u == 19 && v == 23) set(out, floor + 1, CAULDRON);
        if (u == 15 && v == 23) set(out, floor + 6, SEA_LANTERN);

        // A continuous riser, cross pipe and open spout lead to one recessed, walk-up basin.
        if (u == 24 && v == 8) fill(out, floor + 1, floor + 7, WEATHERED_COPPER);
        if (u >= 19 && u <= 24 && v == 8)
            set(out, floor + 6, u == 22 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER);
        if (u >= 16 && u <= 22 && v >= 5 && v <= 11) {
            boolean rim = u == 16 || u == 22 || v == 5 || v == 11;
            set(out, floor - 1, DEEPSLATE_TILES);
            set(out, floor, rim ? STONE_BRICKS : WATER);
        }
        if (Math.abs(u - 19) + Math.abs(v - 8) == 1) set(out, floor + 5, EXPOSED_CUT_COPPER);
        if (u == 19 && v == 8) {
            set(out, floor + 5, WATER);
            fill(out, floor + 1, floor + 4, FALLING_WATER);
        }
        return true;
    }
}
