package city.strata;

import java.util.Arrays;
import static city.strata.Material.*;

final class PlateCityCheck {
    private PlateCityCheck() {}

    static void run() {
        for (long seed : new long[]{0, 37, -813}) {
            Material[] sample = new Material[1600];
            Material[] old = new Material[1600];
            for (int city : new int[]{-1280, 0, 1280}) {
                for (int z = 0; z <= 585; z++) {
                    sample(seed, city, z, sample);
                    for (int level = 0; level < 9; level++) {
                        int top = PlateCity.deck(level);
                        boolean expected = z <= PlateCity.radius(level);
                        check((sample[top + 64] != AIR) == expected, "continuous, nested shelf", city, top, z);
                        if (expected && z >= 25 && z < PlateCity.radius(level) - 8) {
                            check(sample[top + 64 - 24] != AIR, "interior floor", city, top - 24, z);
                        }
                    }
                }
            }
            // Sample across entire old districts, including shores and detached footings.
            for (int z = -675; z <= 675; z += 13) {
                for (int x = -680; x <= 680; x += 15) {
                    Arrays.fill(old, AIR);
                    City.column(seed, x, z, old);
                    sample(seed, x, z, sample);
                    int difference = Arrays.mismatch(old, 0, 110, sample, 0, 110);
                    check(difference < 0, "original coast, piers and tower footings", x, difference - 64, z);
                }
            }
            int floor = PlateCity.deck(7);
            for (int z = 1; z <= 218; z++) {
                sample(seed, 0, z, sample);
                check(sample[floor + 64] != AIR && sample[floor + 65] == AIR && sample[floor + 66] == AIR,
                    "south approach", 0, floor, z);
            }
            sample(seed, 0, 0, sample);
            for (int y = floor + 1; y <= PlateCity.deck(8) + 1; y++) {
                check(sample[y + 64] == LADDER_SOUTH, "transfer ladder", 0, y, 0);
            }
            int furniture = 0, drifts = 0;
            for (int z = 45; z <= 218; z++) {
                for (int x = 6; x <= 23; x++) {
                    sample(seed, x, z, sample);
                    boolean emptyQuarter = z >= 180;
                    if (emptyQuarter) {
                        check(sample[floor + 69] == AIR, "open southern snowfield", x, floor + 5, z);
                        if (sample[floor + 65] == SNOW) drifts++;
                    } else if (z <= 100 && sample[floor + 65] == CAULDRON) furniture++;
                }
            }
            check(furniture > 0 && drifts > 10, "residential fittings and exposed snow", 0, floor, 0);
        }
        System.out.println("Nine nested city plates, original coastline, occupied and snowy districts, and approach passed on three seeds");
    }

    private static void sample(long seed, int x, int z, Material[] target) {
        Arrays.fill(target, AIR);
        PlateCity.column(seed, x, z, target);
    }

    private static void check(boolean pass, String feature, int x, int y, int z) {
        if (!pass) throw new AssertionError(feature + " at " + x + ", " + y + ", " + z);
    }
}
