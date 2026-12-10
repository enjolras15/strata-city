package city.strata;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import static city.strata.Material.*;

/** Sample finished columns on both sides of chunk boundaries, as a rider or walker would encounter them. */
final class OldQuarterCheck {
    private final long seed;
    private final Material[] column = new Material[1600];

    private OldQuarterCheck(long seed) { this.seed = seed; }

    static void run() {
        Set<String> entrances = new HashSet<>();
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            var district = new OldQuarterCheck(seed);
            district.lifts();
            district.road();
            entrances.add(district.washCourt());
            district.compatibility();
        }
        if (entrances.size() < 2) throw new AssertionError("wash court sites never vary");
        System.out.println("Three layouts: freight stops, blocked old core, broken road and drivable bypass, wet courtyard, old coastline passed. Wash courts: " + entrances);
    }

    private void sample(int x, int z) {
        Arrays.fill(column, AIR);
        PlateCity.column(seed, x, z, column, PlateCity.Plan.OLD_QUARTERS);
    }

    private Material at(int y) { return column[y + 64]; }

    private void expect(boolean value, String feature, int x, int y, int z) {
        CityAccessCheck.require(value, feature, seed, x, y, z);
    }

    private void lifts() {
        int axis = TransferTower.FREIGHT_X;
        for (int x = axis - 2; x <= axis + 2; x++) for (int z = -2; z <= 2; z++) {
            sample(x, z);
            for (int y = 9; y <= 1396; y++) expect(at(y) == AIR, "wide car/headroom", x, y, z);
        }
        for (int y : new int[]{8,88,112,1208,1232,1368,1392}) {
            sample(axis - 2, 3); expect(at(y + 1) == (y == 1392 ? AIR : FREIGHT_UP), "freight up", axis - 2, y, 3);
            sample(axis + 2, 3); expect(at(y + 1) == (y == 8 ? AIR : FREIGHT_DOWN), "freight down", axis + 2, y, 3);
            sample(-2, 3); expect(at(y + 1) == WEATHERED_COPPER, "sealed original control", -2, y, 3);
            for (int x = 0; x <= axis + 2; x++) {
                sample(x, 6);
                expect(at(y) != AIR && at(y + 1) == AIR && at(y + 2) == AIR && at(y + 3) == AIR, "road to hoist", x, y, 6);
            }
        }
        sample(axis, 4);
        expect(at(1330) == AIR, "view from ascending cage", axis, 1330, 4);
        sample(PlateCity.PERIOD + axis - 2, 3);
        expect(at(1233) != FREIGHT_UP, "other tower uses road", PlateCity.PERIOD + axis - 2, 1233, 3);
    }

    private void road() {
        int west = PlateCity.PERIOD + TransferTower.RAMP_X - TransferTower.TURN_RADIUS;
        for (int z = -17; z <= 17; z++) {
            int shift = Math.min(13, 17 - Math.abs(z));
            // Locate the surface within this flight independently of its calculated rise.
            for (int lane = -2; lane <= 2; lane++) {
                int x = west - shift + lane;
                sample(x, z);
                int y = 1309;
                while (y <= 1322 && at(y) != CRACKED_STONE_BRICKS) y++;
                expect(y <= 1322 && at(y + 2) == AIR && at(y + 3) == AIR, "open bypass lane", x, y, z);
            }
            if (Math.abs(z) <= 5) {
                sample(west, z);
                for (int y = 1311; y < 1323; y++) expect(at(y) == AIR, "old road broken", west, y, z);
            }
        }
        sample(west, 0);
        expect(at(1284) != AIR, "road one turn below remains", west, 1284, 0);
    }

    private String washCourt() {
        for (int side : new int[]{-1,1}) for (int row : new int[]{58,87}) {
            int y = PlateCity.deck(7);
            sample(side * 19, row + 8);
            if (at(y + 5) != WATER) continue;
            expect(at(y + 4) == FALLING_WATER && at(y) == WATER && at(y - 1) == DEEPSLATE_TILES, "feed to basin", side * 19, y, row + 8);
            for (int u = 0; u <= 15; u++) {
                sample(side * u, row + 8);
                expect(at(y) != AIR && at(y + 1) == AIR && at(y + 2) == AIR, "access from avenue", side * u, y, row + 8);
            }
            for (int u : new int[]{13,16}) {
                sample(side * u, row + 21);
                expect(at(y + 1) == REST_SEAT && at(y + 7) == GRAY_CONCRETE, "sheltered pair of seats", side * u, y, row + 21);
            }
            return side * 19 + "," + (row + 8);
        }
        throw new AssertionError("missing eighth street water supply for " + seed);
    }

    private void compatibility() {
        Material[] old = new Material[1600];
        for (int z = -7000; z < 7000; z += 97) {
            Arrays.fill(old, AIR);
            ContinentalCity.column(seed, 300, z, old);
            sample(300, z);
            expect(Arrays.equals(old, column), "remote plates and coast", 300, 0, z);
        }
    }
}
