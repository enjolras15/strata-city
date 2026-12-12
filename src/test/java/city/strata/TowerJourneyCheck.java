package city.strata;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import static city.strata.Material.*;

/** Follow actual road marks between distinct terminals and look for accidental through shafts. */
final class TowerJourneyCheck {
    private final Material[] blocks = new Material[1600];
    private final long seed;
    private boolean extended;

    private TowerJourneyCheck(long seed) { this.seed = seed; }

    static void run() {
        Set<TowerNetwork.Tower> upperSites = new HashSet<>();
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            TowerJourneyCheck test = new TowerJourneyCheck(seed);
            TowerNetwork home = TowerNetwork.at(seed, 0, 0);
            if (home.arrival(7).x() != 0 || home.arrival(7).z() != 0
                    || home.arrival(7).kind() != TransferTower.Kind.FREIGHT
                    || home.departure(7).kind() != TransferTower.Kind.SPIRAL) throw new AssertionError("home route");
            upperSites.add(home.departure(7));
            test.region(0, 0, true);
            test.region(-1280, -1280, true);
            test.region(1280, 3840, false);
            test.extended = true;
            test.region(0, 0, true);
            test.region(-1280, -1280, true);
            for (int i = 0; i < 9; i++)
                System.out.println("Site " + seed + " L" + (i+1) + " " + LayerJourney.district(seed,0,0,i)
                        + " arrives " + home.arrival(i));
            test.sample(0, 214);
            test.check(test.at(1232) != AIR && test.at(1392) == AIR, "spawn shelf", 0, 1232, 214);
            for (int y = 1233; y < 1410; y++) test.check(test.at(y) == AIR, "open sky", 0, y, 214);
            System.out.println("Layout " + seed + " eighth street leads via z=" + home.street(7).bendZ
                    + " to " + home.departure(7));
        }
        if (upperSites.size() < 2) throw new AssertionError("same destination in every seed");
        System.out.println("Nine independent spans, all transfer walks, end stops, bypasses and coastal limits passed");
    }

    private void region(int cx, int cz, boolean full) {
        TowerNetwork plan = TowerNetwork.at(seed, cx, cz);
        Set<String> used = new HashSet<>();
        for (int level = 0; level < 9; level++) {
            TowerNetwork.Tower tower = plan.arrival(level);
            if (tower == null) {
                if (full || plan.departure(level) != null) throw new AssertionError("missing link " + level);
                continue;
            }
            int x = tower.x(), z = tower.z();
            check(used.add(x + "," + z), "coincident towers", x, level, z);
            check(tower.equals(TowerNetwork.at(seed, x, z).atFooting(x, z)), "unstable footing", x, level, z);
            check(tower.top() - tower.bottom() == (level == 0 ? 104 : 160), "non-adjacent layers", x, level, z);
            check(plan.district(level, x, z) == PlateCity.District.HOUSING, "housing at tower", x, level, z);
            int base = tower.bottom(), top = tower.top();
            sample(x, z);
            check(at(base + 20) == DEEPSLATE_TILES && at(top + 5) == DEEPSLATE_TILES, "tower core", x, base, z);
            check(at(top + 58) != DEEPSLATE_TILES, "core extends above top", x, top, z);
            if (tower.kind() == TransferTower.Kind.FREIGHT) {
                for (int side : new int[]{-2, 2}) {
                    int control = x + TransferTower.FREIGHT_X + side;
                    sample(control, z + 3);
                    for (int y = 9; y <= 1393; y++) {
                        boolean up = side < 0 && (y == base + 1 || y == top - 23);
                        boolean down = side > 0 && (y == top - 23 || y == top + 1);
                        check((at(y) == FREIGHT_UP) == up && (at(y) == FREIGHT_DOWN) == down,
                                "lift outside its span", control, y, z + 3);
                    }
                }
                sample(x + TransferTower.FREIGHT_X, z);
                for (int y = base + 1; y <= top + 4; y++) check(at(y) == AIR, "shaft clearance", x, y, z);
            } else {
                int west = x + TransferTower.RAMP_X - TransferTower.TURN_RADIUS;
                sample(west, z);
                for (int y = top - 81; y < top - 73; y++) check(at(y) == AIR, "broken spiral", west, y, z);
                for (int v = -17; v <= 17; v++) {
                    int bypass = west - Math.min(13, 17 - Math.abs(v));
                    int y = top - 96 + TransferTower.halfSteps(-22, v) / 2;
                    sample(bypass, z + v);
                    check(at(y) == CRACKED_STONE_BRICKS && at(y + 2) == AIR && at(y + 3) == AIR,
                            "detour lane", bypass, y, z + v);
                }
            }
            if (plan.departure(level) != null) follow(tower, plan.departure(level), plan.street(level));
        }
    }

    private void follow(TowerNetwork.Tower a, TowerNetwork.Tower b, Avenue avenue) {
        int y = a.top(), x = a.x(), z = a.z();
        int dz = Integer.signum(avenue.bendZ - z), dx = 0;
        z += dz * 16;
        int unmarked = 0;
        for (int steps = 0; steps < 3200; steps++) {
            sample(x, z);
            switch (at(y)) {
                case WAY_EAST -> { dx = 1; dz = 0; unmarked = 0; }
                case WAY_WEST -> { dx = -1; dz = 0; unmarked = 0; }
                case WAY_NORTH -> { dx = 0; dz = -1; unmarked = 0; }
                case WAY_SOUTH -> { dx = 0; dz = 1; unmarked = 0; }
                default -> unmarked++;
            }
            check(unmarked < 32, "lost street markings", x, y, z);
            for (int side = -1; side <= 1; side++) {
                int u = x + side * dz, v = z - side * dx;
                sample(u, v);
                check(at(y) != AIR && at(y) != WATER && at(y + 1) == AIR && at(y + 2) == AIR && at(y + 3) == AIR,
                        "blocked transfer walk", u, y, v);
            }
            if (x == b.x() && Math.abs(z - b.z()) == 16) return;
            x += dx;
            z += dz;
        }
        throw new AssertionError("route never reached " + b);
    }

    private void sample(int x, int z) {
        Arrays.fill(blocks, AIR);
        if (extended) LayerJourney.column(seed, x, z, blocks);
        else PlateCity.column(seed, x, z, blocks, PlateCity.Plan.STAGGERED);
    }

    private Material at(int y) { return blocks[y + 64]; }

    private void check(boolean value, String feature, int x, int y, int z) {
        CityAccessCheck.require(value, feature, seed, x, y, z);
    }
}
