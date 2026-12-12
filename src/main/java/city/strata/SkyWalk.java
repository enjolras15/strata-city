package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Three old inspection walks. Each returns to the street at the far end of its machinery. */
final class SkyWalk {
    private SkyWalk() {}

    static void draw(Material[] out, long key, int level, int s, int u, int y) {
        int a = Math.abs(s);
        if (a >= 28 && a <= 32 && u >= 4 && u <= 16) {
            set(out, y, a == 28 || a == 32 ? EXPOSED_CUT_COPPER : RIVET_PLATE);
            if (u == 5 && a == 30) set(out, y, CAGED_LAMP);
        }
        switch (level) {
            case 6 -> gantry(out, key, s, u, y);
            case 8 -> extractor(out, key, s, u, y);
            case 9 -> meridian(out, key, s, u, y);
            default -> throw new IllegalArgumentException("Unknown upper walk " + level);
        }
    }

    // The road is a solid spine through a pair of open hoist wells. The transparent
    // walkway hangs from the crane rails. Its midpoint bulges out over the old trolley.
    private static void gantry(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s), d = Math.abs(u);
        if (a <= 26 && d >= 6 && d <= 21) {
            fill(out, y - 14, y, AIR);
            set(out, y - 15, d == 8 || d == 18 ? OXIDE_BEAM : POLISHED_BLACKSTONE);
            if (d == 6 || d == 21 || a == 26) {
                fill(out, y - 14, y, DEEPSLATE_TILES);
                set(out, y - 4, RIVET_PLATE);
                set(out, y + 1, IRON_BARS);
                if (a % 9 == 0 && d != 21) set(out, y - 8, SEA_LANTERN);
            }
            int trolley = u > 0 ? 0 : (int) (key & 15) - 8;
            if (Math.abs(s - trolley) <= 5 && d >= 8 && d <= 18) {
                fill(out, y - 14, y - 12, GRAY_CONCRETE);
                set(out, y - 11, d == 8 || d == 18 ? OXIDE_BEAM : DRAIN_GRATE);
                if (d == 14 && Math.abs(s - trolley) == 3) set(out, y - 11, SEA_LANTERN);
            }
            if (u > 0) {
                int width = 2 + Math.max(0, 4 - a / 2);
                int offset = Math.abs(u - 14);
                if (offset <= width) {
                    boolean rim = offset == width;
                    set(out, y, rim ? OXIDE_BEAM : a % 8 == 6 ? DRAIN_GRATE : GLASS);
                    if (rim && a < 26) set(out, y + 1, IRON_BARS);
                    if (offset == 3 && a == 0) set(out, y + 1, REST_SEAT);
                }
                if (a == 26 && offset < width) set(out, y + 1, AIR);
            }
        }
        int high = y + 32 + (int) (key & 7);
        if (Math.abs(a - 20) <= 1 && d <= 22) {
            if (d >= 20) fill(out, y - 14, high, RIVET_PLATE);
            fill(out, high, high + 3, a == 20 ? OXIDE_BEAM : POLISHED_BASALT);
            if (d >= 10) fill(out, high + 7 - d, high + 9 - d, OXIDE_BEAM);
            if (a == 20 && d == 10) set(out, high - 4, CAGED_LAMP);
        }
        if (a <= 23 && (d == 12 || d == 16)) {
            fill(out, high - 5, high - 3, RIVET_PLATE);
            if (a == 20) fill(out, high - 2, high - 1, OXIDE_BEAM);
            if (u > 0 && (a == 12 || a == 20)) {
                fill(out, y + 2, high - 6, CHAIN);
                set(out, y + 3, CAGED_LAMP);
            }
            if (u < 0 && Math.abs(s - ((int) (key & 15) - 8)) == 3)
                fill(out, y - 10, high - 6, CHAIN);
        }
    }

    // A stalled fan in a deep intake. The slatted windbreak opposite caught a bank
    // of snow. Melt drips onto the two resonators inside its hollow base.
    private static void extractor(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s);
        if (u <= -13 && u >= -22 && a <= 30) {
            for (int h = 1; h <= 59; h++) {
                int b = h - 30, r = s * s + b * b;
                Material m = null;
                if (r > 26 * 26) {
                    if (u <= -17) m = a % 12 < 2 ? POLISHED_BASALT : GRAY_CONCRETE;
                } else if (r >= 23 * 23) {
                    m = u == -13 || u == -17 ? OXIDE_BEAM : RIVET_PLATE;
                } else if (r <= 25) {
                    m = u == -13 ? WEATHERED_COPPER : RIVET_PLATE;
                } else if (u == -22) {
                    m = POLISHED_BLACKSTONE;
                } else if (u == -16 || u == -15) {
                    // Six vanes, each broader at its outer edge.
                    int x = (key & 1) == 0 ? s : -s;
                    if (Math.abs(4 * b - x) <= a || Math.abs(b - 3 * x) * 3 <= Math.abs(b)
                            || Math.abs(b + x) * 3 <= Math.abs(b)) m = WEATHERED_COPPER;
                } else if (u == -19 && (s == 0 || b == 0)) m = OXIDE_BEAM;
                if (u == -13 && r >= 23 * 23 && r < 24 * 24
                        && (a <= 1 || Math.abs(b) <= 1 || Math.abs(a - Math.abs(b)) <= 1))
                    m = CAGED_LAMP;
                if (m != null) set(out, y + h, m);
            }
        }
        if (a <= 30 && u == -12 && a % 6 == 0) {
            fill(out, y + 1, y + 5, POLISHED_BASALT);
            set(out, y + 6, CAGED_LAMP);
        }
        if (u >= 18 && u <= 22 && a < 29) {
            if (u == 19 && a % 6 == 0) fill(out, y + 1, y + 18, OXIDE_BEAM);
            if (u == 19 && a <= 24) {
                fill(out, y + 1, y + 6, RIVET_PLATE);
                set(out, y + 2, a % 6 == 0 ? CAGED_LAMP : WEATHERED_COPPER);
            }
            if (a <= 24) {
                for (int h = 7; h < 18; h += 3) {
                    if (u == 19 || u == 20) set(out, y + h + u - 19, WEATHERED_COPPER);
                }
            }
            if (u >= 20) {
                int rise = 23 - u + (int) (hash(key, s >> 2, u) & 1);
                fill(out, y + 1, y + rise, SNOW_BLOCK);
                set(out, y + rise + 1, SNOW);
            }
        }
        if (a <= 10 && u >= 8 && u <= 19) {
            set(out, y, SPRUCE_PLANKS);
            if (u >= 12 || a >= 6) {
                set(out, y + 8, u == 12 || a == 10 ? OXIDE_BEAM : RIVET_PLATE);
                set(out, y + 9, SNOW);
            }
            if (a == 10 && u == 8) fill(out, y + 1, y + 7, POLISHED_BASALT);
            if (a <= 4 && u == 17) set(out, y + 7, WEATHERED_COPPER);
            if (a == 3 && u == 17) set(out, y + 1, s > 0 ? DRIP_WOOD : DRIP_TIN);
            if (a == 1 && u == 10) set(out, y + 1, REST_SEAT);
        }
    }

    // The brass rings have lost their roof. Walk through a field of points of light
    // below the glass, or sit beneath the missing dome to look at the real sky.
    private static void meridian(Material[] out, long key, int s, int u, int y) {
        int a = Math.abs(s), d = Math.abs(u);
        if (d > 4 && !(u >= 4 && u <= 17 && a <= 32)) {
            int rise = Math.max(0, (d - 14) / 3 + (int) (hash(key, s >> 2, u >> 2) & 1) - 1);
            fill(out, y + 1, y + rise, SNOW_BLOCK);
            set(out, y + rise + 1, SNOW);
        }
        if (Math.abs(a - 18) <= 1 && d <= 22) {
            int crown = 5 + (int) Math.sqrt(22 * 22 - u * u);
            int next = d == 22 ? 1 : 5 + (int) Math.sqrt(22 * 22 - (d + 1) * (d + 1));
            fill(out, y + next, y + crown + 1, a == 18 ? EXPOSED_CUT_COPPER : RIVET_PLATE);
            set(out, y + crown + 2, SNOW);
            if (d >= 20) fill(out, y + 1, y + 6, POLISHED_BASALT);
            if (a == 18 && d % 5 == 0) set(out, y + next - 1, CAGED_LAMP);
        }
        if (u >= 4 && a <= 30 && Math.abs(u - 14) <= 2)
            set(out, y, u == 14 ? RIVET_PLATE : DEEPSLATE_TILES);
        if (a == 12 && u == 14) set(out, y, CHIME_PLATE);
        int r = s * s + (u - 13) * (u - 13);
        if (r <= 81) {
            fill(out, y - 5, y + 3, AIR);
            set(out, y - 6, POLISHED_BLACKSTONE);
            if (r > 60) {
                fill(out, y - 5, y - 1, DEEPSLATE_TILES);
                set(out, y, EXPOSED_CUT_COPPER);
            } else {
                long star = hash(key, s, u);
                if ((star & 15) == 0 || r == 0) {
                    int height = y - 4 + (int) ((star >>> 5) & 3);
                    fill(out, y - 5, height, POLISHED_BLACKSTONE);
                    set(out, height, (star & 16) == 0 ? SEA_LANTERN : OCHRE_FROGLIGHT);
                }
                set(out, y, GLASS);
            }
            if (a == 1 && u == 20) set(out, y + 1, REST_SEAT);
        }
    }
}
