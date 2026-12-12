package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Two abandoned radio dishes frame an open, unlit southern horizon. */
final class Horizon {
    private Horizon() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        if (z <= 5) return;
        int a = Math.abs(x);
        long wear = hash(seed, x >> 2, z >> 2);
        int v = z - 45;
        int r = radius(a, v > 4 ? 4 + (v - 4) * 2 : v);
        if (a <= 4 && z <= 35) {
            approach(out, a, z, top);
        } else if (r <= 32) {
            lookout(out, x, v, r, top, wear);
        } else if (a >= 40 && a <= 102) {
            dish(out, x, a - 71, z - 35, top, wear);
        } else if ((wear & 7) < 5) {
            set(out, top + 1, SNOW);
        }
    }

    private static int radius(int x, int z) {
        return (int) Math.round(Math.sqrt(x * x + z * z));
    }

    // The stairs leave the light of the road, rising one block every three.
    private static void approach(Material[] out, int a, int z, int top) {
        int step = (z - 6) / 3;
        int y = top + step;
        boolean tread = step > 0 && z % 3 == 0;
        fill(out, top + 1, y - 1, TUFF);
        if (a < 4) {
            set(out, y, tread ? STONE_BRICK_STAIRS_SOUTH : a == 3 ? WEATHERED_COPPER : SMOOTH_STONE);
        } else {
            fill(out, y, y + 1, POLISHED_BASALT);
            if (z == 9 || z == 18 || z == 27) {
                set(out, y + 1, OCHRE_FROGLIGHT);
                set(out, y + 2, SMOOTH_STONE_SLAB);
            }
        }
    }

    private static void lookout(Material[] out, int x, int v, int r, int top, long wear) {
        int a = Math.abs(x);
        if (r > 14) {
            int y = top + (33 - r) / 2;
            fill(out, top + 1, y, (wear & 3) == 0 ? STONE_BRICKS : TUFF);
            if ((wear & 7) < 6) set(out, y + 1, SNOW);
            return;
        }
        int y = top + 9;
        fill(out, top + 1, y - 1, GRAY_CONCRETE);
        // A bronze meridian through concentric declination rings, visible
        // from the stairs even after the dial's instrument has gone.
        int d = radius(x, v);
        boolean ring = d == 4 || d == 9 || d == 13;
        boolean spoke = a == 0 || v == 0 || a == Math.abs(v);
        set(out, y, ring ? WEATHERED_COPPER : spoke ? EXPOSED_CUT_COPPER : DEEPSLATE_TILES);
        if (r == 14 && a > 4) set(out, y + 1, SMOOTH_STONE_SLAB);
        if (a == 6 && v == 2) set(out, y + 1, REST_SEAT);
        if (a == 0 && v == 4) set(out, y + 1, SIGNAL_SKY);
    }

    private static void dish(Material[] out, int x, int u, int v, int top, long wear) {
        int r = radius(u, v);
        boolean west = x < 0;
        int size = west ? 27 : 20;
        int pivot = top + (west ? 47 : 30);
        int a = Math.abs(u), b = Math.abs(v);
        boolean axis = a == 0 || b == 0;
        boolean rib = axis || Math.abs(a - b) <= 1;
        if (r > size + 3) {
            if ((wear & 7) < 5) set(out, top + 1, SNOW);
            return;
        }
        set(out, top, r == size || axis ? WEATHERED_COPPER : STONE_BRICKS);
        if (!axis && (wear & 3) == 0) set(out, top + 1, SNOW);

        // Four hollow bays below the rotating mount. The tilt is shared
        // by the reflector skin, its exposed ribs and the receiver struts.
        if (r <= 13) fill(out, top + 1, top + (r > 11 ? 1 : 3), POLISHED_BASALT);
        if (r <= 10 && r >= 6 && Math.min(a, b) >= 2) {
            fill(out, top + 4, pivot - 13, (wear & 3) == 0 ? TUFF : GRAY_CONCRETE);
            fill(out, pivot - 18, pivot - 17, DEEPSLATE_TILES);
        }
        if (r <= 11) {
            fill(out, pivot - 13, pivot - 11, POLISHED_BASALT);
            set(out, pivot - 10, WEATHERED_COPPER);
            if (r == 11) set(out, pivot - 9, IRON_BARS);
        }
        if (r > size) return;
        int tilt = Math.floorDiv(v * (west ? 2 : -2), 5);
        int curve = r * r / (size * 2);
        int face = pivot + tilt + curve;
        if (r <= 6) fill(out, pivot - 9, face - 2, POLISHED_BASALT);
        if (rib) fill(out, face - 5, face - 2, DEEPSLATE_TILES);
        boolean missing = !west && u > 3 && v < -3 && r > 13 && r < size - 1;
        if (!missing || rib) {
            fill(out, face - 2, face - 1, r == size ? POLISHED_BASALT : LIGHT_GRAY_CONCRETE);
            set(out, face, r == size ? WEATHERED_COPPER : rib ? IRON_BLOCK : WHITE_TERRACOTTA);
            if (r == size) set(out, face + 1, IRON_BARS);
        }
        if (axis && r < size) {
            int brace = pivot + tilt + size + size / 2 - r;
            fill(out, brace - 2, brace, POLISHED_BASALT);
        }
        if (r <= 2) {
            int receiver = pivot + size + size / 2;
            fill(out, receiver - 6, receiver + 1, WEATHERED_COPPER);
            set(out, receiver - 7, OCHRE_FROGLIGHT);
            if (r == 0) fill(out, receiver + 2, receiver + 5, IRON_BARS);
        }
    }
}
