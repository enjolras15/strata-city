package city.strata;

import static city.strata.City.fill;
import static city.strata.City.set;
import static city.strata.Material.*;

/** The old street follows two existing tower approaches and one transverse expansion joint. */
final class Avenue {
    private final TowerNetwork.Tower from, to;
    final int bendZ;

    Avenue(TowerNetwork.Tower from, TowerNetwork.Tower to) {
        this.from = from;
        this.to = to;
        // The south court can break through several decks. Cross on its north bank.
        int northBank = from.z() - PlateCity.local(from.z()) + 128;
        bendZ = Math.min(northBank, Math.max(from.z(), to.z()) + 128);
    }

    private static boolean between(int value, int a, int b) {
        return value >= Math.min(a, b) && value <= Math.max(a, b);
    }

    void draw(Material[] out, int x, int z, int top) {
        // Leave both terminal halls intact, including the old sealed doors.
        if (Math.abs(x - from.x()) <= 4 && Math.abs(z - from.z()) <= 12
                || Math.abs(x - to.x()) <= 4 && Math.abs(z - to.z()) <= 12) return;
        int east = Integer.signum(to.x() - from.x());
        int first = Integer.signum(bendZ - from.z());
        int last = Integer.signum(to.z() - bendZ);
        // At each corner the plate itself points into the next leg.
        if (Math.abs(x - to.x()) <= 4 && between(z, bendZ, to.z())) {
            pave(out, top, x - to.x(), (z - bendZ) * last, Math.abs(z - to.z()),
                last > 0 ? WAY_SOUTH : WAY_NORTH);
        } else if (Math.abs(z - bendZ) <= 4 && between(x, from.x(), to.x())) {
            pave(out, top, z - bendZ, (x - from.x()) * east, Math.abs(x - to.x()),
                east > 0 ? WAY_EAST : WAY_WEST);
        } else if (Math.abs(x - from.x()) <= 4 && between(z, from.z(), bendZ)) {
            pave(out, top, x - from.x(), (z - from.z()) * first, Math.abs(z - bendZ),
                first > 0 ? WAY_SOUTH : WAY_NORTH);
        }
    }

    private static void pave(Material[] out, int top, int offset, int along, int remaining, Material arrow) {
        int side = Math.abs(offset);
        if (side <= 3) {
            if (side < 3) fill(out, top + 1, top + 4, AIR);
            if (side == 3 || (along & 15) == 0) set(out, top, POLISHED_ANDESITE);
            if (offset == 0 && (along % 32 == 0 || along == 16 || remaining == 16)) set(out, top, arrow);
            if (side == 1 && (along % 32 == 31 || along == 15 || remaining == 17)) set(out, top, EXPOSED_CUT_COPPER);
        }
        if (side == 4 && along % 64 == 27 && remaining > 24) {
            fill(out, top + 1, top + 2, POLISHED_BASALT);
            set(out, top + 3, SEA_LANTERN);
            set(out, top + 4, WEATHERED_COPPER);
        }
    }
}
