package city.strata;

import java.util.Arrays;
import static city.strata.DistantJourney.*;
import static city.strata.Material.*;

/** Follow the pavement in the finished world, independently of the road's bend formula. */
final class JourneyCheck {
    private final Material[] blocks = new Material[1600];
    private final long seed;
    private final DistantJourney plan;

    private JourneyCheck(long seed) {
        this.seed = seed;
        this.plan = DistantJourney.at(seed);
    }

    static void run() {
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            JourneyCheck check = new JourneyCheck(seed);
            check.approach();
            check.ring();
            check.navigation();
            for (Stop stop : check.plan.stops) check.visit(stop);
        }
        System.out.println("Distant stations: three complete circuits, both directions and six walk-ins passed");
    }

    private void approach() {
        Material[] original = new Material[blocks.length];
        for (int[] point : new int[][]{{0, 16}, {7, 248}, {-114, 341}, {113, 343}, {0, 492},
                {0, -343}, {-1280, 0}, {X + 49, 256}, {-X + 49, -256}, {X + 77, 0}, {0, -Z - 77}}) {
            int x = point[0], z = point[1];
            Arrays.fill(original, AIR);
            Snowmelt.column(seed, x, z, original);
            sample(x, z);
            int mismatch = Arrays.mismatch(original, blocks);
            check(mismatch < 0, "changed outside journey", x, mismatch - 64, z);
        }
        for (int z = 16; z <= Z; z++) walk(0, z, TOP);
        expect(4, TOP + 1, 229, SIGNAL_HOME);
        expect(-4, TOP + 1, 229, SIGNAL_HOME);
        expect(0, TOP + 1, Z + 7, SIGNAL_HOME);
        for (int n = 0; n <= 15; n++) walk(0, -Z - n, TOP);
        for (int u = -8; u <= 8; u++) walk(u, -Z - 15, TOP);
        expect(8, TOP + 1, -Z - 16, FLOUR_BIN);
        expect(0, TOP + 1, -Z - 16, KNEADING_TABLE);
        expect(-8, TOP + 1, -Z - 16, RATION_OVEN);
        expect(1, TOP + 3, -Z - 21, GLASS);
    }

    private void ring() {
        int x = 0, z = Z, dx = 1, dz = 0, centre = 0, widestBend = 0;
        for (int metre = 0; metre < LENGTH; metre++) {
            if (Math.abs(x) == X && Math.abs(z) == Z) {
                int previous = dx;
                dx = dz;
                dz = -previous;
            }
            check(project(x, z) == metre, "incorrect circuit reference", x, TOP, z);
            // At each mitred corner the inner stripe turns before the outer one.
            boolean corner = X - Math.abs(x) < 6 && Z - Math.abs(z) < 6;
            centre = corner ? 0 : centreFromEdge(x, z, -dz, dx, centre);
            widestBend = Math.max(widestBend, Math.abs(centre));
            // Every adjacent pair of seven-wide strips overlaps by at least six blocks.
            for (int d = centre - 3; d <= centre + 3; d++) {
                int u = x - dz * d, v = z + dx * d;
                sample(u, v);
                Material floor = at(TOP);
                check(floor == POLISHED_ANDESITE || floor == WHITE_TERRACOTTA || floor == EXPOSED_CUT_COPPER,
                        "discontinuous carriageway", u, TOP, v);
                for (int y = 1; y <= 4; y++)
                    check(at(TOP + y) == AIR, "obstructed carriageway", u, TOP + y, v);
            }
            x += dx;
            z += dz;
        }
        check(x == 0 && z == Z && centre == 0 && widestBend >= 10, "circuit closure or bends", x, TOP, z);
    }

    private int centreFromEdge(int x, int z, int nx, int nz, int previous) {
        // Search from the last measured position. At a station the copper apron
        // can replace one of the edge markers, but the opposite one must remain.
        for (int i = 0; i < 3; i++) {
            int d = previous + (i == 0 ? 0 : i == 1 ? -1 : 1);
            if (Math.abs(d) > 16) continue;
            sample(x + nx * (d + 4), z + nz * (d + 4));
            Material outer = at(TOP);
            if (!marker(outer) && outer != EXPOSED_CUT_COPPER) continue;
            sample(x + nx * (d - 4), z + nz * (d - 4));
            Material inner = at(TOP);
            if (marker(inner) || marker(outer) && inner == EXPOSED_CUT_COPPER) return d;
        }
        throw new AssertionError("Road edges lost at " + x + ", " + z + " (seed " + seed + ")");
    }

    private boolean marker(Material floor) {
        return floor == WEATHERED_COPPER || floor == SEA_LANTERN;
    }

    private void navigation() {
        check(delta(LENGTH - 1, 1) == 2 && delta(1, LENGTH - 1) == -2, "wraparound", 0, TOP, Z);
        int seen = 0;
        for (Stop stop : plan.stops) {
            int m = stop.metre();
            check(project(stop.x(), stop.z()) == m && (seen & stop.station().bit()) == 0,
                    "misplaced or repeated stop", stop.x(), TOP, stop.z());
            for (int side : new int[]{-1, 1}) {
                int from = m + side * 32;
                Stop target = plan.next(from, 0);
                check(stop.equals(target) && delta(from, target.metre()) == -side * 32,
                        "wrong direction near stop", stop.x(), TOP, stop.z());
            }
            seen |= stop.station().bit();
        }
        check(seen == COMPLETE && plan.next(0, seen) == null, "incomplete station set", 0, TOP, Z);
        int known = 0, from = 0;
        for (int i = 0; i < plan.stops.length; i++) {
            Stop next = plan.next(from, known);
            check(next != null && (known & next.station().bit()) == 0, "repeated destination", 0, TOP, Z);
            for (Stop other : plan.stops) {
                if ((known & other.station().bit()) == 0)
                    check(Math.abs(delta(from, next.metre())) <= Math.abs(delta(from, other.metre())),
                            "closer unvisited station", other.x(), TOP, other.z());
            }
            known |= next.station().bit();
            from = next.metre();
        }
        check(known == COMPLETE && plan.next(from, known) == null, "journey completion", 0, TOP, Z);
    }

    private void visit(Stop stop) {
        // Local turns, ending with the signal itself. Walk up to the adjacent block.
        int[][] route = switch (stop.station()) {
            case WIND -> new int[][]{{0, 27}, {6, 27}, {6, 39}};
            case FIELD -> new int[][]{{0, 16}, {-8, 16}, {-8, 49}, {-48, 49}, {-48, 51}};
            case SKY -> new int[][]{{0, 49}};
            case LIBRARY -> new int[][]{{0, 18}, {-9, 18}, {-9, 38}, {0, 38}, {0, 40}};
            case TRAIN -> new int[][]{{0, 29}, {98, 29}};
            case TEMPLE -> new int[][]{{0, 24}, {16, 24}, {16, 43}, {0, 43}, {0, 48}};
        };
        int u = 0, v = 0, y = TOP;
        for (int[] turn : route) {
            int dx = Integer.signum(turn[0] - u), dz = Integer.signum(turn[1] - v);
            if (dx != 0 && dz != 0) throw new AssertionError("non-axial walk");
            while (u != turn[0] || v != turn[1]) {
                int x = stop.x() + u, z = stop.z() + v;
                if (stop.station() == Station.SKY && v >= 9 && v <= 33 && v % 3 == 0)
                    expect(x, ++y, z, STONE_BRICK_STAIRS_SOUTH);
                walk(x, z, y);
                u += dx;
                v += dz;
            }
        }
        expect(stop.x() + u, y + 1, stop.z() + v, stop.station().signal);
        if (seed == 7211213509329551183L)
            System.out.printf("Layout %d %s entrance X=%d Z=%d, signal X=%d Y=%d Z=%d%n",
                    seed, stop.station(), stop.x(), stop.z(), stop.x() + u, y + 1, stop.z() + v);
    }

    private void walk(int x, int z, int y) {
        sample(x, z);
        Material floor = at(y), feet = at(y + 1);
        check(floor != AIR && floor != WATER && (feet == AIR || feet == SNOW)
                && at(y + 2) == AIR && at(y + 3) == AIR, "blocked walk", x, y, z);
    }

    private void sample(int x, int z) {
        Arrays.fill(blocks, AIR);
        DistantJourney.column(seed, x, z, blocks);
    }

    private void expect(int x, int y, int z, Material expected) {
        sample(x, z);
        check(at(y) == expected, "expected " + expected + ", found " + at(y), x, y, z);
    }

    private Material at(int y) { return blocks[y + 64]; }

    private void check(boolean ok, String feature, int x, int y, int z) {
        CityAccessCheck.require(ok, feature, seed, x, y, z);
    }
}
