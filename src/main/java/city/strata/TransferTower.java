package city.strata;

import static city.strata.City.fill;
import static city.strata.City.set;
import static city.strata.Material.*;

/** Tower-local historic core, road and later external freight cage. */
final class TransferTower {
    enum Kind { LEGACY, FREIGHT, SPIRAL }
    static final int FREIGHT_X = 14;
    static final int RAMP_X = -38;
    static final int TURN_RADIUS = 22;
    static final int HALF_WIDTH = 5;
    private static final int INNER = TURN_RADIUS - HALF_WIDTH, OUTER = TURN_RADIUS + HALF_WIDTH;

    private TransferTower() {}

    static Kind kind(long seed, int centerX, int centerZ) {
        int tower = Math.floorDiv(centerX, PlateCity.PERIOD);
        int pair = Math.floorDiv(tower, 2);
        int order = pair == 0 && centerZ == 0 ? 0 : (int) (City.hash(seed, pair, centerZ) & 1);
        return (Math.floorMod(tower, 2) ^ order) == 0 ? Kind.FREIGHT : Kind.SPIRAL;
    }

    static boolean inYard(int x, int z, Kind kind) {
        int west = switch (kind) {
            case FREIGHT -> -9;
            case SPIRAL -> -79;
            case LEGACY -> -70;
        };
        return x >= west && x <= 10 && Math.abs(z) <= 36;
    }

    // Heights in half blocks. Each straight climbs eight blocks; the entire corner is level.
    static int halfSteps(int u, int v) {
        if (u >= INNER) return v >= INNER ? 0 : v <= -INNER ? 16 : (INNER - v) * 16 / (2 * INNER);
        if (v <= -INNER) return u <= -INNER ? 32 : 16 + (INNER - u) * 16 / (2 * INNER);
        if (u <= -INNER) return v >= INNER ? 48 : 32 + (v + INNER) * 16 / (2 * INNER);
        return 48 + (u + INNER) * 16 / (2 * INNER);
    }

    static void draw(Material[] out, int x, int z, int last, Kind kind) {
        int u = x - RAMP_X, radius = Math.max(Math.abs(u), Math.abs(z));
        boolean ramp = kind != Kind.FREIGHT && radius <= OUTER;
        boolean hall = Math.abs(x) <= 8 && Math.abs(z) <= 12;
        boolean aisle = Math.abs(x) <= 4 && Math.abs(z) >= 10 && Math.abs(z) <= 29;
        boolean spur = kind != Kind.FREIGHT && x >= RAMP_X + OUTER + 1 && x <= 4 && Math.abs(Math.abs(z) - TURN_RADIUS) <= 4;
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
            if (kind != Kind.LEGACY && hall) {
                // The old lift doors are bricked shut. The original core remains a landmark.
                if (Math.abs(x) <= 2 && Math.abs(z) <= 2) fill(out, 9, summit + 5, DEEPSLATE_TILES);
                if (Math.abs(x) <= 2 && z == 3) {
                    for (int floor = 8; floor <= summit; floor = nextStop(floor)) {
                        fill(out, floor + 1, floor + 4, Math.abs(x) == 2 ? WEATHERED_COPPER : POLISHED_BASALT);
                    }
                }
            }
        }
        if (kind == Kind.SPIRAL) damagedRoad(out, u, z, summit);
        // The ground stop meets the southwest corner from the outside of the helix.
        if (kind != Kind.FREIGHT && (x >= RAMP_X - TURN_RADIUS - 4 && x <= 4 && z >= OUTER + 1 && z <= OUTER + 7
                || Math.abs(u + TURN_RADIUS) <= 4 && z >= TURN_RADIUS && z <= OUTER)) {
            set(out, 8, POLISHED_ANDESITE);
            fill(out, 9, 13, AIR);
        }
    }

    private static void damagedRoad(Material[] out, int u, int v, int summit) {
        if (Math.abs(v) > INNER || u > -INNER || u < -40) return;
        int rise = halfSteps(-TURN_RADIUS, v);
        int y = summit - 96 + rise / 2;
        if (u >= -OUTER && Math.abs(v) <= 5) fill(out, y - 1, y + 3, AIR);
        // A later bypass swings outward before the gap, then rejoins the old road at grade.
        int offset = Math.min(13, INNER - Math.abs(v));
        int lane = u + TURN_RADIUS + offset;
        if (Math.abs(lane) > 4) return;
        fill(out, y + 1, y + 4, AIR);
        set(out, y - 1, EXPOSED_CUT_COPPER);
        set(out, y, CRACKED_STONE_BRICKS);
        if ((rise & 1) != 0) set(out, y + 1, SMOOTH_STONE_SLAB);
        if (Math.abs(v) < 15 && (lane == -4 || lane == 4 && Math.abs(v) < 5)) {
            set(out, y + 1, POLISHED_BASALT);
            set(out, y + 2, IRON_BARS);
        }
        if (Math.abs(v) == 10) fill(out, y - 4, y - 2, POLISHED_BASALT);
    }

    private static int nextStop(int floor) {
        if (floor == 8) return PlateCity.deck(0) - 24;
        return floor + (Math.floorMod(floor - PlateCity.deck(0), 160) == 0 ? 136 : 24);
    }

    static void freightLanding(Material[] out, int x, int z, int last) {
        int u = x - FREIGHT_X;
        if (x < 4 || x > FREIGHT_X + 6 || z < -5 || z > 10) return;
        int summit = PlateCity.deck(last);
        boolean shaft = Math.abs(u) <= 2 && Math.abs(z) <= 2;
        // Leave the lower core's east wall standing between the new doorways.
        if (x >= 9) fill(out, 9, summit + 7, AIR);
        if (Math.abs(u) == 3 && Math.abs(z) == 3) {
            fill(out, 8, summit + 7, POLISHED_BASALT);
            for (int y = 24; y < summit + 6; y += 16) set(out, y, WEATHERED_COPPER);
        }
        if (u == -3 && z == -1 || u == 3 && z == 1) fill(out, 9, summit + 7, CHAIN);
        for (int y = 8; y <= summit; y = nextStop(y)) {
            if (shaft) continue;
            boolean concourse = z >= 4 && z <= 8;
            if (x < 9 && !concourse) continue;
            fill(out, y - 1, y, POLISHED_ANDESITE);
            if (concourse) fill(out, y + 1, y + 4, AIR);
            if (Math.abs(u) <= 2 && z == -3 || Math.abs(u) == 3 && Math.abs(z) <= 1)
                set(out, y + 1, IRON_BARS);
            if (z == 3 && u == -2 && y < summit) set(out, y + 1, FREIGHT_UP);
            if (z == 3 && u == 2 && y > 8) set(out, y + 1, FREIGHT_DOWN);
            if (u == 4 && z == 6) set(out, y, SEA_LANTERN);
        }
        if (x >= 9 && Math.abs(u) <= 3 && Math.abs(z) <= 3) {
            set(out, summit + 7, z == -3 || z == 3 || u == 0 ? WEATHERED_COPPER : IRON_BARS);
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
