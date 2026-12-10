package city.strata;

import java.util.Arrays;
import static city.strata.Material.*;

/** Checks the actual sampled blocks across tower boundaries, vehicle lanes and lift stops. */
final class ContinentalCityCheck {
    private final Material[] column = new Material[1600];
    private final long seed;

    private ContinentalCityCheck(long seed) { this.seed = seed; }

    static void run() {
        for (long seed : new long[]{0, 37, -813}) {
            ContinentalCityCheck city = new ContinentalCityCheck(seed);
            city.plates();
            city.stations();
            city.ramp();
        }
        System.out.println("Continental plates connect across 20 km; nested edges, exposed spawn, lift stops and spiral lanes passed on three seeds");
    }

    private void sample(int x, int z) {
        Arrays.fill(column, AIR);
        ContinentalCity.column(seed, x, z, column);
    }

    private Material at(int y) { return column[y + 64]; }

    private void plates() {
        for (int x = -10240; x <= 10240; x += 13) {
            sample(x, 95);
            for (int level = 0; level < 9; level++) {
                int y = PlateCity.deck(level);
                require(at(y) != AIR && at(y - 24) != AIR, "unbroken spine and vault floor", x, y, 95);
            }
        }
        int[] width = new int[9];
        for (int z = -7350; z <= 7350; z += 21) {
            sample(310, z);
            for (int level = 0; level < 9; level++) if (at(PlateCity.deck(level)) != AIR) width[level] += 21;
        }
        for (int level = 0; level < 9; level++) {
            int expected = ContinentalCity.halfWidth(level) * 2;
            require(Math.abs(width[level] - expected) < 230, "measured plate width", 310, level, width[level]);
            if (level > 0) require(width[level - 1] > width[level], "nested footprint", 310, level, width[level]);
        }
        sample(0, 214);
        require(at(1232) != AIR && at(1392) == AIR, "snow reaches spawn", 0, 1232, 214);
        for (int y = 1233; y <= 1425; y++) require(at(y) == AIR, "open approach", 0, y, 214);
        sample(0, 343);
        require(at(1232) == AIR && at(1392) == AIR, "stepped light court", 0, 1232, 343);
    }

    private void stations() {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            sample(x, z);
            for (int y = 9; y <= 1395; y++) require(at(y) == AIR, "free hoistway", x, y, z);
        }
        for (int level = 0; level < 9; level++) for (int floor : new int[]{PlateCity.deck(level) - 24, PlateCity.deck(level)}) {
            sample(2, 3); require(at(floor + 1) == LIFT_DOWN, "down call", 2, floor, 3);
            sample(-2, 3); require(at(floor + 1) == (floor == 1392 ? AIR : LIFT_UP), "up call", -2, floor, 3);
            sample(0, 4); require(at(floor) != AIR && at(floor + 1) == AIR && at(floor + 2) == AIR, "safe exit", 0, floor, 4);
        }
        sample(-2, 3); require(at(9) == LIFT_UP, "ground station", -2, 9, 3);
        sample(2, 3); require(at(9) != LIFT_DOWN, "ground terminus", 2, 9, 3);
    }

    private void ramp() {
        for (int side = 0; side < 4; side++) for (int lane = -3; lane <= 3; lane++) {
            int previous = -1;
            for (int step = -22; step <= 22; step++) {
                int u = switch (side) { case 0 -> 22 + lane; case 1 -> -step; case 2 -> -22 - lane; default -> step; };
                int v = switch (side) { case 0 -> -step; case 1 -> -22 - lane; case 2 -> step; default -> 22 + lane; };
                int x = TransferTower.RAMP_X + u;
                sample(x, v);
                // Find the road surface independently of the planner, including the seam between turns.
                int nominal = 1232 + side * 8 + (step + 22) * 8 / 44;
                int surface = -1;
                for (int y = nominal - 3; y <= nominal + 3; y++) {
                    if (at(y) == POLISHED_ANDESITE && at(y + 1) != IRON_BARS) {
                        surface = y * 2 + (at(y + 1) == SMOOTH_STONE_SLAB ? 1 : 0);
                        require(at(y + 2) == AIR && at(y + 3) == AIR && at(y + 4) == AIR, "rider clearance", x, y, v);
                        break;
                    }
                }
                require(surface >= 0 && (previous < 0 || surface >= previous && surface - previous <= 1), "half-step lane", x, nominal, v);
                previous = surface;
            }
        }
        for (int x = -17; x <= 4; x++) for (int z = 19; z <= 25; z++) {
            sample(x, z);
            require(at(1232) != AIR && at(1233) == AIR && at(1234) == AIR, "street meets ramp", x, 1232, z);
        }
    }

    private void require(boolean pass, String feature, int x, int y, int z) {
        CityAccessCheck.require(pass, feature, seed, x, y, z);
    }
}
