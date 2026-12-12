package city.strata;

import static city.strata.City.fill;
import static city.strata.City.hash;
import static city.strata.City.set;
import static city.strata.Material.*;

/** The old centre road runs into a void on both decks. One crossing was built
 * to carry material. The other is the window wall of a fallen building.
 * All coordinates are local to the approach, with z increasing northwards. */
final class IndustrialCrossing {
    private IndustrialCrossing() {}

    static void draw(Material[] out, long seed, int level, int x, int z, int top) {
        int a = Math.abs(x);
        long wear = hash(seed, x >> 1, z >> 1);
        int near = 22 + (int) (hash(seed, x >> 1, 1) & 3);
        int far = 50 - (int) (hash(seed, x >> 2, 2) & 3);
        if (a <= 6) {
            near += 3;
            far -= 2;
        }
        int lip = Math.max(0, a - 73);
        near += lip;
        far -= lip;
        if (z >= near && z <= far) {
            fill(out, top - 40, top, AIR);
            if (z <= near + 1 && (hash(seed, x >> 1, 9) & 3) == 0) set(out, top - 2, IRON_BARS);
        } else {
            boolean broken = z >= near - 2 && z <= far + 2;
            fill(out, top - 7, top - 1, GRAY_CONCRETE);
            if (a % 12 <= 2) fill(out, top - 11, top - 7, POLISHED_BASALT);
            if (broken) set(out, top, CRACKED_STONE_BRICKS);
            else if (a <= 5) set(out, top, a == 5 ? WHITE_TERRACOTTA : SMOOTH_STONE);
            if (z == 21 && a <= 5) {
                set(out, top + 1, x % 2 == 0 ? POLISHED_BLACKSTONE : EXPOSED_CUT_COPPER);
                if (a == 5) set(out, top + 2, OCHRE_FROGLIGHT);
            }
        }
        if (level == 5) mill(out, seed, x, z, top, wear);
        else survey(out, seed, x, z, top, wear);
    }

    private static void mill(Material[] out, long seed, int x, int z, int y, long wear) {
        int a = Math.abs(x);
        // The loading dock has lost its deck. Follow the feed pipe from the
        // near manifold through two bends to the mill's receiving collar.
        if (x >= -18 && x <= 0 && z == 16 || x >= 0 && x <= 12 && z == 52)
            set(out, y, x % 6 == 0 ? OCHRE_FROGLIGHT : EXPOSED_CUT_COPPER);
        if (z >= 16 && z <= 52 && x >= -22 && x <= 16) {
            int d = Math.min(Math.max(Math.abs(x + 18), z - 34),
                    Math.min(Math.max(Math.abs(z - 34), Math.max(-18 - x, x - 12)),
                            Math.max(Math.abs(x - 12), 34 - z)));
            boolean joint = (x <= -14 || x >= 8) ? z == 24 || z == 44 : x % 7 == 2 || x % 7 == -5;
            if (d <= (joint ? 4 : 3)) {
                int h = Math.max(0, d - 1);
                fill(out, y - 7 + h, y - h, joint ? EXPOSED_CUT_COPPER : CYAN_TERRACOTTA);
                if (d == 2 && joint) set(out, y - 1, OCHRE_FROGLIGHT);
            }
            if (x == -18 && (z == 16 || z == 34) || x == 12 && (z == 34 || z == 52))
                set(out, y, OCHRE_FROGLIGHT);
        }
        if (a >= 24 && a <= 47 && z >= 18 && z <= 45)
            vessel(out, a - 36, z - 32, y, 62 + (int) (hash(seed, x < 0 ? -1 : 1, 0) & 31), 10);
        if (a >= 40 && a <= 86 && z >= 51)
            vessel(out, a - (a < 63 ? 51 : 74), z - 63, y,
                    29 + (int) (hash(seed, x < 0 ? -2 : 2, a < 63 ? 1 : 2) & 31), 10);

        // Pressurised return lines arch over the gap and disappear into the towers.
        if (a <= 29 && z >= 26 && z <= 30) {
            int drop = Math.abs(z - 28) == 2 ? 1 : 0;
            fill(out, y + 24 + drop, y + 28 - drop, a % 8 == 0 ? WEATHERED_COPPER : POLISHED_BASALT);
            if (a == 8 && z == 28) {
                fill(out, y + 14, y + 23, CHAIN);
                fill(out, y + 12, y + 13, OCHRE_FROGLIGHT);
            }
        }
        if (a >= 44 && a <= 80 && z >= 10 && z <= 59) {
            int t = (a - 44) % 8;
            if (t < 5) fill(out, y + 13, y + 16, z % 10 == 1 ? POLISHED_BASALT : WEATHERED_COPPER);
            if (z == 10 || z == 54) {
                if (t == 0) fill(out, y + 1, y + 12, POLISHED_BASALT);
                fill(out, y + 11, y + 12, DEEPSLATE_TILES);
            }
        }
        // The concrete shells enclose rows of abandoned growing beds on both
        // sides of the only line where the hopper, bench and oven still work.
        if (a <= 33 && z >= 56 && z <= 75) {
            int roof = y + 26 - a / 6;
            boolean rib = a % 8 == 0;
            fill(out, roof, roof + 1, rib ? POLISHED_BASALT : z < 60 ? GLASS : GRAY_CONCRETE);
            if (a == 33 || z == 75 || z == 56 && a >= 5) {
                fill(out, y + 1, roof - 1, rib ? POLISHED_BASALT : LIGHT_GRAY_CONCRETE);
                if (!rib && a != 33) fill(out, y + 6, y + 14, (wear & 7) == 0 ? AIR : GLASS);
            }
            if (z == 56 && a <= 4) {
                fill(out, y + 8, roof, DEEPSLATE_TILES);
                set(out, y + 7, a == 3 ? OCHRE_FROGLIGHT : WEATHERED_COPPER);
            }
            if (a >= 16 && a <= 30 && z >= 59 && z <= 72) {
                int bed = (a - 16) % 6;
                if (bed <= 3) set(out, y + 1, bed == 0 || bed == 3 ? POLISHED_ANDESITE : MUD_BRICKS);
                if (bed == 1) {
                    set(out, y + 7, z % 5 == 0 ? SEA_LANTERN : IRON_BLOCK);
                    if (z % 5 == 0) fill(out, y + 8, roof - 1, CHAIN);
                }
            }
            if (a <= 10 && z >= 66 && z <= 70) {
                int unit = a < 4 ? 0 : 8;
                int d = Math.abs(a - unit);
                if (d <= 2 && z >= 67) {
                    fill(out, y + 1, y + 5, x < -4 ? BROWN_TERRACOTTA : POLISHED_BASALT);
                    if (z == 67 && d <= 1) set(out, y + 3, OCHRE_FROGLIGHT);
                    if (d <= 1 && z >= 68) {
                        int height = x < -4 ? 50 : 17;
                        fill(out, y + 6, y + height, x < -4 ? POLISHED_BASALT : CYAN_TERRACOTTA);
                        set(out, y + height, EXPOSED_CUT_COPPER);
                    }
                }
                if (z == 66 && d == 0) set(out, y + 1, x > 0 ? FLOUR_BIN : x == 0 ? KNEADING_TABLE : RATION_OVEN);
                if (z == 66 && d == 1) set(out, y, OCHRE_FROGLIGHT);
            }
        }
    }

    private static void vessel(Material[] out, int u, int v, int y, int height, int radius) {
        int r = (int) Math.round(Math.sqrt(u * u + v * v));
        if (r > radius + 1) return;
        if (r <= radius) {
            fill(out, y - 40, y + 2, POLISHED_BASALT);
            if (r >= radius - 1) {
                fill(out, y + 3, y + height, u == 0 || v == 0 ? GRAY_CONCRETE : CYAN_TERRACOTTA);
                for (int h = 8; h < height; h += 14) set(out, y + h, EXPOSED_CUT_COPPER);
            }
            fill(out, y + height, y + height + 5 - r / 2, GRAY_CONCRETE);
            if (r <= 1) fill(out, y + height + 5, y + height + 10, POLISHED_BASALT);
        } else {
            set(out, y + height, DEEPSLATE_TILES);
            set(out, y + height + 1, IRON_BARS);
        }
    }

    private static void survey(Material[] out, long seed, int x, int z, int y, long wear) {
        // A line of leaning bays once continued across the void. The surviving
        // cut ends frame the view of the far camp from the blocked centre.
        int a = Math.abs(x);
        if (a >= 7 && a <= 10 && (z <= 22 || z >= 52 && z <= 57)) {
            int height = z < 23 ? 12 + (int) (wear & 3) : 5 + (int) (wear & 1);
            if (z == 9 || z == 10 || z == 21 || z == 22 || z == 52 || z == 53) {
                fill(out, y + 1, y + height, GRAY_CONCRETE);
                if (a == 8) fill(out, y + height + 1, y + height + 3, IRON_BARS);
            }
        }
        if (z <= 21 && z >= 9 && a >= 7 && a <= 10) fill(out, y + 11, y + 12, DEEPSLATE_TILES);
        if (z == 10 && a < 7) fill(out, y + 11, y + 12, EXPOSED_CUT_COPPER);

        // A toppled building, its old window grid now facing up. The thick
        // windowless spine of the facade bears the load of a vehicle.
        int u = Math.abs(x - 42);
        if (u <= 12 && z >= 21 && z <= 55) {
            int bay = (z - 21) % 7;
            int drop = Math.max(0, u - 3) / 3;
            boolean window = u >= 6 && u < 11 && bay >= 2 && bay <= 5;
            boolean broken = (hash(seed, x < 42 ? -3 : 3, (z - 21) / 7) & 1) == 0;
            if (!window) {
                fill(out, y - 5 - drop, y - drop, u == 4 || bay == 0 ? GRAY_CONCRETE :
                        (wear & 3) == 0 ? CRACKED_STONE_BRICKS : LIGHT_GRAY_CONCRETE);
                if (bay == 0) fill(out, y - 18, y - 6 - drop, POLISHED_BASALT);
                if (u == 12) fill(out, y - 18, y - drop, GRAY_CONCRETE);
            } else if (!broken) set(out, y - 2, TINTED_GLASS);
            if (u == 4 && bay <= 1) set(out, y + 1, IRON_BARS);
            if (u == 5 && bay == 0) set(out, y + 1, EXPOSED_CUT_COPPER);
        }
        // Staggered, snow-filled footprints lead east, then double back. The
        // centre lane is kept level so wind-blown snow never conceals a pit.
        if (x >= 0 && x <= 42 && (z >= 15 && z <= 20 || z >= 56 && z <= 60)) {
            int centre = z < 21 ? 18 : 58;
            if (z == centre + ((x / 2) % 2) && x % 2 == 0) set(out, y, DEEPSLATE_TILES);
            else if (Math.abs(centre - z) >= 2 && (wear & 3) != 0) set(out, y + 1, SNOW);
        }
        if (x < -23 && x > -80 && z >= 54 && z <= 74) {
            int col = (-x - 24) % 19;
            int high = y + 34 + (int) (hash(seed, (-x - 24) / 19, 16) & 63);
            if (col <= 15) {
                int top = high - col / 2;
                if (col == 0 || col == 15 || z == 54 || z == 74) {
                    fill(out, y + 1, top, col % 4 == 0 ? POLISHED_BASALT : GRAY_CONCRETE);
                    if (z == 54 && col % 4 != 0 && col != 15) {
                        for (int h = y + 3; h < top - 2; h += 5)
                            fill(out, h, h + 2, (wear & 3) == 0 ? AIR : TINTED_GLASS);
                    }
                }
                if (col < 7) fill(out, top, top + 1, POLISHED_ANDESITE);
            }
        }
        // A draughting table, folding seat and a survey tripod tipped toward
        // the district. The ochre-on-paper plan follows the same dog-leg.
        if (x >= -11 && x <= 11 && z >= 60 && z <= 73) {
            if (z == 73 || z == 60) {
                if (a == 10) fill(out, y + 1, y + 7, POLISHED_BASALT);
            }
            if (x <= 3) fill(out, y + 7, y + 8, BROWN_TERRACOTTA);
            if (x == 3 && (z == 60 || z == 73)) fill(out, y + 1, y + 6, EXPOSED_CUT_COPPER);
            if (x == -8 && z == 63) set(out, y + 1, REST_SEAT);
            if (x >= -8 && x <= 0 && z >= 64 && z <= 68) {
                boolean line = (z == 65 || z == 67) && x < 0 || x == -1 && z == 66;
                set(out, y + 1, line ? EXPOSED_CUT_COPPER : WHITE_TERRACOTTA);
                if (z == 68 && x == -7) {
                    fill(out, y + 4, y + 6, CHAIN);
                    set(out, y + 3, OCHRE_FROGLIGHT);
                }
            }
            if (z == 62 && x >= 5 && x <= 7) {
                set(out, y + 1, POLISHED_BASALT);
                if (x == 6) {
                    fill(out, y + 2, y + 3, POLISHED_BASALT);
                    set(out, y + 4, EXPOSED_CUT_COPPER);
                }
            }
            if (x == 6 && z >= 60 && z <= 63) set(out, y + 4, z == 60 ? SEA_LANTERN : WEATHERED_COPPER);
        }
    }
}
