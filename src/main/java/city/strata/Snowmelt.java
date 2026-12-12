package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** An aqueduct on the rim of the stepped light well. Coordinates are relative to
 * its crossing, so the collectors, pipes and mill are built as a single network. */
final class Snowmelt {
    static final int CROSSING = 343;
    static final int SHELTER = 248;
    static final int BANK = 48;
    private Snowmelt() {}

    static void column(long seed, int x, int z, Material[] out) {
        PlateCity.column(seed, x, z, out, PlateCity.Plan.STAGGERED);
        int dx = PlateCity.local(x), dz = PlateCity.local(z);
        int a = Math.abs(dx);
        if (a > BANK + 94 || dz < 156 || dz > 492) return;
        int cx = x - dx, cz = z - dz;
        long district = hash(seed ^ 0x7a2cf97aL, cx, cz);
        boolean source = cx == 0 && cz == 0;
        // The last staffed hatchery was unique. Other catchments range from an
        // empty rain stop to an outlying mill, and only exist on inland plates.
        int ribbon = ContinentalCity.REGION;
        if (!source && ((district & 3) == 0
                || Math.abs(Math.floorMod(cz + ribbon / 2, ribbon) - ribbon / 2) > 2560)) return;
        int level = source ? 7 : 3 + (int) ((district >>> 9) % 5);
        int top = PlateCity.deck(level);
        boolean mill = source || (district & 12) == 4;
        int v = dz - CROSSING;
        int b = Math.abs(v);
        if (a >= BANK) {
            if (b > 46 || !(dx < 0 ? mill : source)) return;
            int u = a - BANK;
            fill(out, top - 33, top + 95, AIR);
            if (dx < 0) RationMill.draw(out, district, u, v, top);
            else WaterArchive.draw(out, district, u, v, top);
            // Pile caps bear on the next shelf where the upper pavement has fallen away.
            if (out[top - 32 + 64] != AIR) {
                int y = top - 34;
                while (y > 8 && out[y + 64] == AIR) y--;
                fill(out, y + 1, top - 33, POLISHED_BASALT);
            }
            return;
        }
        int stop = Math.abs(dz - SHELTER);
        if (a <= 22 && stop <= 15) {
            bed(out, top, a, stop);
            fill(out, top + 1, top + 72, AIR);
            RainShelter.draw(out, district, dx, dz - SHELTER, top);
            return;
        }
        // The original avenue and its supply branches all have a seven-block carriageway.
        boolean branch = dx < 0 ? mill : source;
        int width = dz < SHELTER ? 6 + Math.max(0, 16 - (stop - 15)) :
            5 + Math.max(0, 17 - (stop - 15));
        width = Math.max(width, Math.max(0, 15 - b / 2));
        boolean trunk = a <= width;
        if (trunk || branch && b <= 5) {
            int across = trunk ? a : b;
            int along = trunk ? v : a;
            boolean junction = b <= 5 && (branch || a == 0);
            bed(out, top, across, along);
            fill(out, top + 1, top + 11, AIR);
            if (across == 3) set(out, top, !trunk && dx < 0 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER);
            if (across == 0 && Math.floorMod(along, 11) <= 3) set(out, top, WHITE_TERRACOTTA);
            if (across == (trunk ? width : 5) && !junction && dz >= 229 && dz < 464) {
                set(out, top, POLISHED_BLACKSTONE);
                set(out, top + 1, IRON_BARS);
                if (Math.floorMod(along, 18) == 0) {
                    fill(out, top + 1, top + 3, POLISHED_BASALT);
                    set(out, top + 4, dx < 0 ? OCHRE_FROGLIGHT : SEA_LANTERN);
                    set(out, top + 5, GRAY_CONCRETE);
                }
            }
            if (a <= 12 && (b == 7 || b == 8) && (a == 9 || a == 10))
                fill(out, top + 1, top + 2, WEATHERED_COPPER);
        }
        if (dz < 266 || dz > 451) return;
        // Bundles under the cold and warm branches run into the central header.
        if (branch && b >= 6 && b <= 9 && a >= 4) {
            fill(out, top - 5, top - 3, a % 9 == 0 ? POLISHED_BLACKSTONE :
                    dx < 0 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER);
            if (a % 9 == 0) fill(out, top - 6, top - 2, POLISHED_BASALT);
        }
        if (a == 6 || a == 7) {
            fill(out, top - 6, top - 4, v % 12 == 0 ? POLISHED_BLACKSTONE : CYAN_TERRACOTTA);
            if (v % 12 == 0) fill(out, top - 8, top - 3, POLISHED_BASALT);
        }
        if (a <= 5 && v % 12 == 0) fill(out, top - 8, top - 3, DEEPSLATE_TILES);
        // A reciprocating pair of tall gates. The vacant space under the crown
        // keeps the far buildings framed until the walk turns sideways.
        int gate = Math.abs(b - 42);
        if (gate <= 3 && a <= 12) {
            int h = top + (v < 0 ? 31 : 47);
            if (a >= 8) {
                fill(out, top - 10, h, a == 9 || a == 10 ? POLISHED_BASALT : GRAY_CONCRETE);
                if (a < 12 && gate < 3) {
                    int foot = top - 13;
                    while (foot > 8 && out[foot + 64] == AIR) foot--;
                    fill(out, foot + 1, top - 11, a == 8 ? POLISHED_BASALT : GRAY_CONCRETE);
                    for (int y = top - 15; y > foot + 2; y -= 40)
                        fill(out, y - 1, y, DEEPSLATE_TILES);
                }
                fill(out, top + 1, top + 3, DEEPSLATE_TILES);
                if (a == 8 && gate == 0) fill(out, top + 5, top + 7, dx < 0 ? OCHRE_FROGLIGHT : SEA_LANTERN);
            }
            if (gate <= 2) {
                fill(out, h - 2 - Math.max(0, a - 4), h, DEEPSLATE_TILES);
                fill(out, h + 1, h + 2, WEATHERED_COPPER);
                set(out, h + 3, IRON_BARS);
                fill(out, top - 12, top - 8, GRAY_CONCRETE);
            }
            if (gate == 0 && a == 3) {
                fill(out, h - 10, h - 3, CHAIN);
                set(out, h - 11, OCHRE_FROGLIGHT);
            }
        }
        if (gate > 3 && b < 42 && (a == 9 || a == 10)) {
            int y = top + 20 + (v + 10) * (v + 10) / 103;
            fill(out, y, y + 1, dx < 0 ? BROWN_TERRACOTTA : CYAN_TERRACOTTA);
            if (b % 12 == 0 && b > 10) {
                fill(out, top - 6, y - 1, CHAIN);
                fill(out, top - 8, top - 7, DEEPSLATE_TILES);
            }
        }
        if (a >= 8 && a <= 11 && b % 12 == 0 && b > 10 && b < 42)
            fill(out, top - 8, top - 7, DEEPSLATE_TILES);
        if (b == 0 && a >= 6 && a <= 10 && branch)
            set(out, top, dx < 0 ? OCHRE_FROGLIGHT : SEA_LANTERN);
    }

    private static void bed(Material[] out, int top, int across, int along) {
        boolean rib = across == 4 || Math.floorMod(along, 12) == 0;
        fill(out, top - (rib ? 6 : 3), top - 1, rib ? DEEPSLATE_TILES : GRAY_CONCRETE);
        set(out, top, Math.floorMod(along, 7) == 0 ? STONE_BRICKS : POLISHED_ANDESITE);
    }
}
