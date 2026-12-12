package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** The two long streets run between tower footings. The returns avoid their loading aprons.
 * Distances along the ring start at the old waterworks junction and increase to the east. */
final class DistantJourney {
    static final int X = 3200, Z = 640, LENGTH = 4 * (X + Z), TOP = PlateCity.deck(7);
    private static final int HALF = LENGTH / 2;
    private static final ThreadLocal<DistantJourney> CACHE = new ThreadLocal<>();

    enum Station {
        WIND(SIGNAL_WIND, WindFarm::draw),
        FIELD(SIGNAL_FIELD, Airfield::draw),
        SKY(SIGNAL_SKY, Horizon::draw),
        LIBRARY(SIGNAL_LIBRARY, SnowLibrary::draw),
        TRAIN(SIGNAL_TRAIN, StillTrain::draw),
        TEMPLE(SIGNAL_TEMPLE, LampTemple::draw);

        final Material signal;
        final Builder builder;
        Station(Material signal, Builder builder) {
            this.signal = signal;
            this.builder = builder;
        }

        int bit() { return 1 << ordinal(); }
    }

    interface Builder { void draw(Material[] out, long seed, int x, int z, int top); }
    record Stop(Station station, int x, int z) {
        int metre() { return z > 0 ? Math.floorMod(x, LENGTH) : HALF - x; }
    }

    final long seed;
    final Stop[] stops = new Stop[6];
    static final int COMPLETE = (1 << Station.values().length) - 1;

    static DistantJourney at(long seed) {
        DistantJourney plan = CACHE.get();
        if (plan == null || plan.seed != seed) {
            plan = new DistantJourney(seed);
            CACHE.set(plan);
        }
        return plan;
    }

    private DistantJourney(long seed) {
        this.seed = seed;
        // Pair the alternatives so each direction has a refuge, a machine and a place to look up.
        Station[] kinds = Station.values();
        for (int i = 0; i < 3; i++) {
            int base = i == 0 ? 824 : i == 1 ? 2344 : 1472;
            int z = i < 2 ? Z : -Z;
            boolean swap = (hash(seed, i, 617) & 1) != 0;
            for (int sign : new int[]{-1, 1}) {
                int x = sign * (base + ((int) hash(seed, sign, i + 511) & 511) - 256);
                int slot = sign == 1 ? i : 5 - i;
                stops[slot] = new Stop(kinds[swap ? 5 - slot : slot], x, z);
            }
        }
    }

    static int project(int x, int z) {
        int u = Math.max(-X, Math.min(X, x)), v = Math.max(-Z, Math.min(Z, z));
        if (X - Math.abs(x) < Z - Math.abs(z))
            return x > 0 ? X + Z - v : LENGTH - (X + Z - v);
        return z >= 0 ? Math.floorMod(u, LENGTH) : HALF - u;
    }

    static int delta(int from, int to) {
        return Math.floorMod(to - from + HALF, LENGTH) - HALF;
    }

    Stop next(int from, int known) {
        Stop result = null;
        int best = Integer.MAX_VALUE;
        for (Stop stop : stops) {
            int distance = Math.abs(delta(from, stop.metre()));
            if ((known & stop.station.bit()) == 0 && distance < best) {
                best = distance;
                result = stop;
            }
        }
        return result;
    }

    static void column(long seed, int x, int z, Material[] out) {
        Snowmelt.column(seed, x, z, out);
        int a = Math.abs(x), b = Math.abs(z);
        if (a <= 6 && z == 229 && a >= 4) {
            if (a == 4) {
                set(out, TOP + 1, SIGNAL_HOME);
                set(out, TOP, WEATHERED_COPPER);
            } else if (a == 5) {
                fill(out, TOP + 1, TOP + 5, POLISHED_BASALT);
                fill(out, TOP + 6, TOP + 7, OCHRE_FROGLIGHT);
                set(out, TOP + 8, WEATHERED_COPPER);
            }
        }
        if (a <= 14 && z >= 493 && z < Z - 5) {
            if (a <= 7) JourneyRoad.pave(out, z, x, false, false);
            if (a == 9 && z % 31 == 1) JourneyRoad.mast(out, TOP, z, SEA_LANTERN);
            return;
        }
        int side = a - X, end = b - Z;
        if (side > 76 || end > 76 || side < -76 && end < -76) return;
        DistantJourney plan = at(seed);
        boolean alongX = end >= side;
        // A spiral's western detour reaches 79 blocks from the next footing at X + 128.
        if (!alongX && x - Integer.signum(x) * X >= TowerNetwork.PITCH / 2 - 79) return;
        int across = alongX ? end : side;
        int metre = project(x, z);
        if (alongX && Math.abs(across) <= 64) {
            for (Stop stop : plan.stops) {
                int u = x - stop.x, v = z - stop.z;
                if (Math.abs(u) > 120 || Math.abs(v) > 64) continue;
                fill(out, TOP - 3, TOP, POLISHED_ANDESITE);
                fill(out, TOP + 1, stop.station == Station.TEMPLE ? TOP + 111 : 1535, AIR);
                stop.station.builder.draw(out, hash(seed, stop.x, stop.z), u, v, TOP);
                if (Math.abs(v) <= 5) {
                    JourneyRoad.pave(out, metre, v, true, false);
                    if (Math.abs(u) <= 3 && v >= 0) set(out, TOP, EXPOSED_CUT_COPPER);
                    if (Math.abs(u) == 6 && v == 5) JourneyRoad.mast(out, TOP, 0, OCHRE_FROGLIGHT);
                }
                return;
            }
        }
        if (a <= 72 && Math.abs(z + Z) <= 64) {
            NightKitchen.draw(out, seed, x, z + Z, TOP);
            if (Math.abs(z + Z) <= 5) JourneyRoad.pave(out, metre, z + Z, true, false);
            return;
        }
        if (Math.abs(end - side) < 88 || z >= 0 && a <= 44) {
            if (Math.abs(across) <= 9) JourneyRoad.pave(out, metre, across, true, false);
            if (z == Z + 7 && a == 0) {
                fill(out, TOP + 1, TOP + 10, POLISHED_BASALT);
                set(out, TOP + 1, SIGNAL_HOME);
                fill(out, TOP + 8, TOP + 9, OCHRE_FROGLIGHT);
            }
            return;
        }
        JourneyRoad.section(out, seed, metre, across, x, z);
    }
}
