package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** An invented wind station. As in A02, the machinery doubles as shelter in a storm. */
final class WindFarm {
    private WindFarm() {}

    static void draw(Material[] out, long seed, int x, int z, int top) {
        if (Math.abs(z) <= 5) return;
        long wear = hash(seed, x >> 3, z >> 1);
        int a = Math.abs(x);
        if ((wear & 7) != 0) set(out, top + 1, SNOW);
        if (z < 0) {
            // Across the road the only buildings are the roots of two masts.
            turbine(out, x + 37, z + 39, top, 61, 30, 2, false);
            turbine(out, x - 41, z + 27, top, 52, 24, 3, true);
            return;
        }

        turbine(out, x, z - 49, top, 68, 35, 1, false);
        turbine(out, x + 78, z - 32, top, 49, 28, 0, true);
        turbine(out, x - 76, z - 42, top, 58, 29, 3, false);

        // The snow piles higher against each slatted break and scours away in its lee.
        if (a >= 6 && a <= 52) {
            int distance = 16 + a / 10 - z;
            if (distance == 0 && a % 17 != 0) {
                fill(out, top + 1, top + 2, WEATHERED_COPPER);
                set(out, top + 3, a % 4 == 0 ? POLISHED_BASALT : IRON_BARS);
                if (a % 4 == 0) set(out, top + 4, SNOW);
            } else if (distance >= 1 && distance <= 5 && (wear & 3) > 0) {
                int drift = distance <= 2 && (wear & 4) != 0 ? 2 : 1;
                fill(out, top + 1, top + drift, SNOW_BLOCK);
                set(out, top + drift + 1, SNOW);
            } else if (distance < 0 && distance >= -3) {
                set(out, top + 1, AIR);
            }
        }
        if (a <= 17 && z >= 21 && z <= 44) {
            shelter(out, x, z, top);
        } else if (a >= 22 && a <= 52 && z >= 26 && z <= 54) {
            int bay = Math.floorDiv(a - 22, 16);
            int row = z < 40 ? 0 : 1;
            long age = hash(seed, (bay + 1) * Integer.signum(x), row);
            dwelling(out, a - 29 - bay * 16, z - 32 - row * 16, top, age);
        }
        if (a <= 2 && z <= 27) {
            set(out, top, a == 2 ? EXPOSED_CUT_COPPER : z > 21 ? SPRUCE_PLANKS : STONE_BRICKS);
            set(out, top + 1, AIR);
        }
        if (a == 4 && (z == 10 || z == 20)) {
            fill(out, top + 1, top + 3, POLISHED_BASALT);
            set(out, top + 4, OCHRE_FROGLIGHT);
            set(out, top + 5, EXPOSED_CUT_COPPER);
            set(out, top + 6, SNOW);
        }
    }

    private static void turbine(Material[] out, int x, int z, int top, int hub, int radius,
                                int phase, boolean broken) {
        int a = Math.abs(x);
        if (a > radius + 1 || z < -13 || z > 9) return;
        int r2 = x * x + z * z;
        if (r2 <= 64) {
            fill(out, top + 1, top + 3, POLISHED_BASALT);
            set(out, top + 4, SNOW);
            if (r2 <= 36) {
                fill(out, top + 4, top + 12, GRAY_CONCRETE);
                set(out, top + 9, WEATHERED_COPPER);
                set(out, top + 13, SNOW);
            }
            if (r2 <= 16) {
                fill(out, top + 13, top + hub / 2, POLISHED_ANDESITE);
                fill(out, top + 15, top + 16, EXPOSED_CUT_COPPER);
            }
            if (r2 <= 8) fill(out, top + hub / 2 + 1, top + hub, LIGHT_GRAY_CONCRETE);
        }

        // A service balcony under the nacelle, with a gap on the damaged side.
        if (r2 <= 35 && (!broken || x <= 2)) {
            set(out, top + hub - 8, WEATHERED_COPPER);
            if (r2 >= 24) set(out, top + hub - 7, IRON_BARS);
        }
        int y = top + hub;
        if (z >= -8 && z <= 8 && a <= 4) {
            int h = a >= 3 || z == 8 ? 2 : 3;
            fill(out, y - h, y + h, z >= 6 ? WEATHERED_COPPER : LIGHT_GRAY_CONCRETE);
            if (a == 4 && z >= 1 && z % 2 != 0) fill(out, y - 1, y + 1, POLISHED_BASALT);
            set(out, y + h + 1, SNOW);
        }
        if (z >= -13 && z <= -9 && a <= 3) {
            int h = a == 3 || z == -13 ? 2 : 3;
            fill(out, y - h, y + h, z == -13 ? EXPOSED_CUT_COPPER : POLISHED_BASALT);
            if (z == -13 && x == 0) set(out, y, broken ? POLISHED_BLACKSTONE : OCHRE_FROGLIGHT);
        }
        if (z == -11 || z == -10) {
            for (int i = 0; i < 3; i++) {
                blade(out, x, z, y, radius, (phase + i * 4) % 12, broken && i == 0);
            }
        }
    }

    // Twelve directions scaled by 100. Sampling in the rotor plane keeps every
    // blade rooted at its hub, including the two short shear fractures.
    private static final int[] SIN = {0, 50, 87, 100, 87, 50, 0, -50, -87, -100, -87, -50};

    private static void blade(Material[] out, int x, int z, int y, int radius, int angle, boolean broken) {
        int sin = SIN[angle], cos = SIN[(angle + 3) % 12];
        for (int dy = -radius; dy <= radius; dy++) {
            int length = x * sin + dy * cos;
            int side = x * cos - dy * sin;
            if (length < 300 || length > radius * 100) continue;
            if (broken && length > radius * 35 + side / 2) continue;
            int width = 270 - length * 2 / radius;
            if (Math.abs(side) > width || z == -10 && Math.abs(side) > width - 65) continue;
            Material skin = length > radius * 83 && length < radius * 93 ? EXPOSED_CUT_COPPER
                    : side > width - 75 ? WEATHERED_COPPER : LIGHT_GRAY_CONCRETE;
            set(out, y + dy, skin);
        }
    }

    private static void shelter(Material[] out, int x, int z, int top) {
        int a = Math.abs(x);
        if (z <= 42) {
            set(out, top, SPRUCE_PLANKS);
            set(out, top + 1, AIR);
        }
        // The roof covers the front of the mast plinth.
        int r2 = x * x + (z - 49) * (z - 49);
        if (r2 > 36 && r2 <= 64) set(out, top + 4, AIR);
        int roof = 11 - a / 4;
        fill(out, top + roof, top + roof + 1, DEEPSLATE_TILES);
        set(out, top + roof + 2, SNOW);
        if (z == 22 && a == 13) fill(out, top + 1, top + roof, POLISHED_BASALT);
        boolean front = z == 24 && a <= 15;
        boolean side = a == 15 && z >= 24 && z <= 42;
        boolean back = z == 42 && a <= 15;
        if (front || side || back) {
            boolean post = a % 5 == 0 && !side || side && z % 6 == 0;
            fill(out, top + 1, top + roof - 1, post ? POLISHED_BASALT : BROWN_TERRACOTTA);
            if (!post && !back) fill(out, top + 2, top + 5, GLASS);
            if (front && a <= 2 || side && z >= 31 && z <= 33) {
                fill(out, top + 1, top + 4, AIR);
                set(out, top + 5, EXPOSED_CUT_COPPER);
            }
        }
        if (a == 6 && (z == 26 || z == 36) || x == 0 && z == 22) {
            fill(out, top + 6, top + roof - 1, CHAIN);
            set(out, top + 5, OCHRE_FROGLIGHT);
        }
        // A warm vent from the mast, tables set back from the doors and seats
        // facing the windows. The traveller can see the other rotors from here.
        if (a <= 3 && z >= 39 && z <= 42) {
            fill(out, top + 1, top + roof, EXPOSED_CUT_COPPER);
            if (z == 39 && a <= 2) {
                fill(out, top + 2, top + 3, a % 2 == 0 ? IRON_BARS : OCHRE_FROGLIGHT);
            }
        }
        if (z == 29 && a >= 8 && a <= 12) set(out, top + 1, SPRUCE_PLANKS);
        if (z == 31 && (a == 9 || a == 11)) set(out, top + 1, REST_SEAT);
        if (z == 40 && a >= 8 && a <= 12) set(out, top + 1, a == 10 ? CAULDRON : MUD_BRICKS);
        if (z == 39 && x == 6) set(out, top + 1, SIGNAL_WIND);
    }

    private static void dwelling(Material[] out, int x, int z, int top, long age) {
        int a = Math.abs(x), b = Math.abs(z);
        if (a > 6 || b > 5) return;
        boolean ruin = (age & 3) == 0;
        if (ruin && x + z > 3) return;
        int roof = 6 + (int) (age >>> 3 & 1);
        set(out, top + roof, WEATHERED_COPPER);
        set(out, top + roof + 1, SNOW);
        if (a > 5 || b > 4) return;
        set(out, top, SPRUCE_PLANKS);
        set(out, top + 1, AIR);
        if (a == 5 || b == 4) {
            fill(out, top + 1, top + roof - 1, a == 5 && b == 4 ? POLISHED_BASALT : MUD_BRICKS);
            if (b == 4 && a >= 2 && a <= 3) fill(out, top + 2, top + 3, GLASS);
            if (z == -4 && a <= 1) fill(out, top + 1, top + 3, AIR);
        }
        if (x == -3 && z == 2) set(out, top + 1, REST_SEAT);
        if (x == -3 && z == 0) set(out, top + 1, SPRUCE_PLANKS);
        if (x == -2 && z == -2 && !ruin) set(out, top + roof - 1, OCHRE_FROGLIGHT);
    }
}
