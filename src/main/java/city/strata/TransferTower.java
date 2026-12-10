package city.strata;

import static city.strata.City.fill;
import static city.strata.City.set;
import static city.strata.Material.*;

/** A square helix with level turning pads beside a passenger hoist. Coordinates are tower-local. */
final class TransferTower {
    static final int RAMP_X = -38;
    static final int TURN_RADIUS = 22;
    static final int HALF_WIDTH = 5;
    private static final int INNER = TURN_RADIUS - HALF_WIDTH, OUTER = TURN_RADIUS + HALF_WIDTH;

    private TransferTower() {}

    static boolean inYard(int x, int z) {
        return x >= -70 && x <= 10 && Math.abs(z) <= 36;
    }

    // Heights in half blocks. Each straight climbs eight blocks; the entire corner is level.
    static int halfSteps(int u, int v) {
        if (u >= INNER) return v >= INNER ? 0 : v <= -INNER ? 16 : (INNER - v) * 16 / (2 * INNER);
        if (v <= -INNER) return u <= -INNER ? 32 : 16 + (INNER - u) * 16 / (2 * INNER);
        if (u <= -INNER) return v >= INNER ? 48 : 32 + (v + INNER) * 16 / (2 * INNER);
        return 48 + (u + INNER) * 16 / (2 * INNER);
    }

    static void draw(Material[] out, int x, int z, int last) {
        int u = x - RAMP_X, radius = Math.max(Math.abs(u), Math.abs(z));
        boolean ramp = radius <= OUTER;
        boolean hall = Math.abs(x) <= 8 && Math.abs(z) <= 12;
        boolean aisle = Math.abs(x) <= 4 && Math.abs(z) >= 10 && Math.abs(z) <= 29;
        boolean spur = x >= RAMP_X + OUTER + 1 && x <= 4 && Math.abs(Math.abs(z) - TURN_RADIUS) <= 4;
        int summit = PlateCity.deck(last);
        if (ramp || hall || aisle || spur) {
            fill(out, 9, summit + 9, AIR);
            if (ramp) spiral(out, u, z, radius, summit);
            if (hall) hall(out, x, z, summit);
            for (int level = 0; level <= last; level++) {
                int top = PlateCity.deck(level);
                landing(out, x, z, top, true, hall, aisle, spur, level == last);
                landing(out, x, z, top - 24, false, hall, aisle, spur, false);
            }
            landing(out, x, z, 8, false, hall, aisle, false, false);
        }
        // The ground stop meets the southwest corner from the outside of the helix.
        if (x >= RAMP_X - TURN_RADIUS - 4 && x <= 4 && z >= OUTER + 1 && z <= OUTER + 7
                || Math.abs(u + TURN_RADIUS) <= 4 && z >= TURN_RADIUS && z <= OUTER) {
            set(out, 8, POLISHED_ANDESITE);
            fill(out, 9, 13, AIR);
        }
    }

    private static void spiral(Material[] out, int u, int v, int radius, int summit) {
        if (radius < INNER) {
            if (Math.abs(u) >= INNER - 3 && Math.abs(v) >= INNER - 3) {
                fill(out, 9, summit, POLISHED_BASALT);
                for (int y = 16; y < summit; y += 32) fill(out, y, y + 1, WEATHERED_COPPER);
            }
            return;
        }
        int rise = halfSteps(u, v);
        boolean eastExit = u == OUTER && Math.abs(Math.abs(v) - TURN_RADIUS) <= 4;
        for (int base = -16; base <= summit; base += 32) {
            int y = base + rise / 2;
            if (y < 8 || y > summit) continue;
            set(out, y - 1, GRAY_CONCRETE);
            set(out, y, POLISHED_ANDESITE);
            if ((rise & 1) != 0) set(out, y + 1, SMOOTH_STONE_SLAB);
            boolean street = eastExit && (Math.floorMod(y - 112, 160) == 0 && v > 0
                    || Math.floorMod(y - 88, 160) == 0 && v < 0);
            boolean groundExit = y == 8 && v == OUTER && Math.abs(u + TURN_RADIUS) <= 4;
            if ((radius == INNER || radius == OUTER) && !street && !groundExit) {
                set(out, y + 1, Math.abs(u) == TURN_RADIUS && v < 0 ? SEA_LANTERN : STONE_BRICKS);
                set(out, y + 2, IRON_BARS);
            }
        }
    }

    private static void hall(Material[] out, int x, int z, int summit) {
        boolean wall = Math.abs(x) >= 7 || Math.abs(z) >= 11;
        if (wall) {
            fill(out, 9, summit + 9, LIGHT_GRAY_CONCRETE);
            for (int y = 32; y <= summit + 7; y += 32) {
                set(out, y, POLISHED_ANDESITE);
                if (Math.abs(x) < 5 || Math.abs(z) < 4) fill(out, y + 4, y + 12, IRON_BARS);
            }
        }
        if (Math.abs(x) == 2 && z == -1) fill(out, 9, summit + 6, IRON_BLOCK);
        set(out, summit + 9, GRAY_CONCRETE);
    }

    private static void landing(Material[] out, int x, int z, int y, boolean street,
                                boolean hall, boolean aisle, boolean spur, boolean roof) {
        if (!hall && !aisle && !(spur && (street ? z > 0 : z < 0))) return;
        if (hall && Math.abs(x) <= 1 && Math.abs(z) <= 1) return;
        fill(out, y - 1, y, POLISHED_ANDESITE);
        if (!hall || Math.abs(x) <= 4 && Math.abs(z) >= 10) fill(out, y + 1, y + 5, AIR);
        if (!hall) return;
        if (Math.max(Math.abs(x), Math.abs(z)) == 2) set(out, y + 1, IRON_BARS);
        if (Math.abs(x) == 5 && z == 6) set(out, y + 1, SEA_LANTERN);
        if (z == 3 && x == -2 && !roof) set(out, y + 1, LIFT_UP);
        if (z == 3 && x == 2 && y > 8) set(out, y + 1, LIFT_DOWN);
    }
}
