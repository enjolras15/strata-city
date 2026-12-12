package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** The east end of a fallen deck rests on the pavement. A leaking seam shelters two chairs. */
final class RainShelter {
    private RainShelter() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        int side = Math.abs(x);
        int end = Math.abs(z);
        long wear = hash(seed, x, z);
        if (side == 5 || z == 0 || end == 12) {
            set(out, top, (wear & 7) == 0 ? CRACKED_STONE_BRICKS : STONE_BRICKS);
        } else if (side > 5 && (wear & 7) == 0) {
            set(out, top, TUFF);
        }
        // The approach runs north to south. A worn parking stripe leads off to the dry bay.
        if (z == -9 && x >= 5 && x <= 11 && (wear & 3) != 0) set(out, top, WHITE_TERRACOTTA);
        if (x >= 6 && x <= 12 && z == 0) set(out, top, POLISHED_BLACKSTONE);

        // Only the western pair of bearings survived. On the other side the broken
        // span has slid down to street level, taking the whole row of drain pipes with it.
        if (x >= -16 && x <= 19 && end <= 9) {
            int underside = top + 1 + (19 - x) * 9 / 10;
            boolean girder = end == 6 || end == 7;
            boolean scar = end >= 8 && x < -10 + (int) (hash(seed, z, 11) & 3);
            if (!scar) {
                if (girder) fill(out, Math.max(top + 1, underside - 2), underside - 1, DEEPSLATE_TILES);
                set(out, underside, girder || z == 0 ? POLISHED_BASALT : GRAY_CONCRETE);
                set(out, underside + 1, (wear & 7) == 0 ? CRACKED_STONE_BRICKS : TUFF);
                set(out, underside + 2, end == 9 ? WEATHERED_COPPER : LIGHT_GRAY_CONCRETE);
                if ((hash(seed, x >> 2, z >> 1) & 3) != 0) set(out, underside + 3, SNOW);
                if (girder && x >= -13 && x <= -12) {
                    fill(out, top + 1, underside - 3, POLISHED_BASALT);
                    fill(out, top + 1, top + 2, STONE_BRICKS);
                    set(out, underside - 5, EXPOSED_CUT_COPPER);
                }
                if (end == 6 && x == -6) {
                    fill(out, top + 8, underside - 3, CHAIN);
                    set(out, top + 7, z < 0 ? OCHRE_FROGLIGHT : SEA_LANTERN);
                }
            }
        }
        // Exposed uprights frame the open road, including the broken-off ends of the east supports.
        if (side == 21 && (end == 5 || end == 13)) {
            int height = end == 5 && x > 0 ? 4 : 19 + (int) (wear & 15);
            fill(out, top + 1, top + height, POLISHED_BASALT);
            set(out, top + 3, WEATHERED_COPPER);
            fill(out, top + height + 1, top + height + 3, IRON_BARS);
        } else if (side >= 17 && end >= 10 && (hash(seed, x >> 1, z >> 1) & 3) != 0) {
            set(out, top + 1, SNOW);
        }

        // Water from the uphill joint collects in a horizontal gutter. Keep five clear
        // blocks under its cracked outlets and an uninterrupted path between seats and vessels.
        if (z == 0 && x >= 6 && x <= 12) {
            if (x == 6) fill(out, top + 8, top + 11, WEATHERED_COPPER);
            set(out, top + 7, x % 2 == 0 ? WEATHERED_COPPER : EXPOSED_CUT_COPPER);
            if (x == 7) set(out, top + 1, DRIP_TIN);
            if (x == 9) set(out, top + 1, DRIP_WOOD);
            if (x == 11) set(out, top + 1, DRIP_STONE);
        }
        if (x == 12 && Math.abs(z) == 2) set(out, top + 6, OCHRE_FROGLIGHT);
        if (z == 3 && (x == 8 || x == 10)) set(out, top + 1, REST_SEAT);
    }
}
