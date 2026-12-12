package city.strata;

import java.util.Arrays;

import static city.strata.Material.*;

/** Walk the composed districts in world coordinates after the tower roads,
 * shafts and the older city generator have all contributed to the column. */
final class LayerRoomsCheck {
    private final Material[] column = new Material[1600];
    private final long seed;
    private final int centreX, streetZ, top;
    private boolean roadside;

    private LayerRoomsCheck(long seed, int level) {
        this.seed = seed;
        var site = LayerJourney.district(seed, 0, 0, level - 1);
        centreX = site.x();
        streetZ = site.z();
        top = PlateCity.deck(level - 1);
    }

    static void run() {
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            for (int level = 1; level <= 9; level++) {
                var room = new LayerRoomsCheck(seed, level);
                room.visit(level);
                room.roadside = true;
                room.visit(level);
            }
        }
        for (long seed = 0; seed < 12; seed++) {
            new LayerRoomsCheck(seed, 3).visit(3);
            new LayerRoomsCheck(seed, 9).visit(9);
        }
        System.out.println("Layers 1–9: walk-ins, diverted routes, working equipment and overlook passed on three seeds");
    }

    private void visit(int level) {
        switch (level) {
            case 1 -> {
                walk(0, 0, 6, 0, 37);
                expect(3, 34, 1, WATER_CAULDRON);
                expect(0, 41, 0, WATER);
            }
            case 2 -> {
                walk(0, 0, 6, 0, 24, 12, 24, 12, 44, 5, 44);
                expect(0, 31, 1, POLISHED_BASALT);
                expect(2, 44, 0, WATER);
                expect(0, 44, 1, FALLING_WATER);
            }
            case 3 -> walk(2, 0, 58, 0, 0);
            case 4 -> {
                walk(0, 0, 6, 0, 30);
                expect(-2, 30, 1, REST_SEAT);
                expect(2, 30, 1, REST_SEAT);
                expect(4, 25, 0, WATER);
            }
            case 5 -> {
                brokenRoad();
                walk(1, 0, 6, 0, 16, -18, 16, -18, 34, 12, 34, 12, 52, 0, 52, 0, 64, 8, 64, -8, 64);
                expect(-18, 24, 0, EXPOSED_CUT_COPPER);
                expect(8, 66, 1, FLOUR_BIN);
                expect(0, 66, 1, KNEADING_TABLE);
                expect(-8, 66, 1, RATION_OVEN);
            }
            case 6 -> {
                brokenRoad();
                walk(1, 0, 6, 0, 18, 42, 18, 42, 58, 0, 58, 0, 62);
                expect(-8, 63, 1, REST_SEAT);
                expect(-4, 65, 1, EXPOSED_CUT_COPPER);
            }
            case 7 -> {
                walk(0, 0, 6, 0, 24, 11, 24, 0, 24, 0, 62);
                expect(11, 22, 2, DRAWER_OPENABLE);
            }
            case 8 -> {
                walk(1, 0, 180, 0, 0);
                expect(0, 0, 0, WAY_NORTH);
                expect(-114, 2, 1, FLOUR_BIN);
            }
            case 9 -> {
                var tower = TowerNetwork.at(seed, 0, 0).arrival(8);
                int x = tower.x() - centreX;
                walk(1, x, streetZ - tower.z() - 17, x, 0, 0, 0);
                walk(0, 0, 0, 0, 18, -9, 18, -9, 38, 0, 38);
                expect(21, 37, 1, LADDER_NORTH);
                walk(1, 0, 0, -centreX, 0, -centreX, streetZ - 209);
                expect(-centreX - 4, streetZ - 190, 1, REST_SEAT);
                expect(-centreX - 2, streetZ - 190, 1, REST_SEAT);
            }
            default -> throw new AssertionError(level);
        }
    }

    private void brokenRoad() {
        expect(0, 21, 1, POLISHED_BLACKSTONE);
        sample(0, 30);
        for (int h = -40; h <= 0; h++)
            CityAccessCheck.require(column[top + h + 64] == AIR, "gap sealed", seed, centreX, top + h, streetZ - 30);
    }

    private void walk(int halfWidth, int... turns) {
        for (int i = 2; i < turns.length; i += 2) {
            int x = turns[i - 2], z = turns[i - 1];
            int dx = Integer.signum(turns[i] - x), dz = Integer.signum(turns[i + 1] - z);
            if (Math.abs(dx) + Math.abs(dz) != 1) throw new AssertionError("Non-axial path");
            while (true) {
                for (int d = -halfWidth; d <= halfWidth; d++) {
                    int u = x + d * dz, v = z - d * dx;
                    sample(u, v);
                    Material floor = column[top + 64], feet = column[top + 65];
                    CityAccessCheck.require(floor != AIR && floor != WATER
                                    && (feet == AIR || feet == SNOW || feet == RAIL_EAST)
                                    && column[top + 66] == AIR && column[top + 67] == AIR,
                            "blocked passage, floor " + floor + ", feet " + feet, seed,
                            centreX + u, top, streetZ - v);
                }
                if (x == turns[i] && z == turns[i + 1]) break;
                x += dx;
                z += dz;
            }
        }
    }

    private void sample(int u, int v) {
        Arrays.fill(column, AIR);
        if (roadside) Roadside.column(seed, centreX + u, streetZ - v, column);
        else LayerJourney.column(seed, centreX + u, streetZ - v, column);
    }

    private void expect(int u, int v, int height, Material expected) {
        sample(u, v);
        Material got = column[top + height + 64];
        CityAccessCheck.require(got == expected, "expected " + expected + ", found " + got,
                seed, centreX + u, top + height, streetZ - v);
    }
}
