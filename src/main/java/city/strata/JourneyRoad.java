package city.strata;

import static city.strata.City.*;
import static city.strata.DistantJourney.*;
import static city.strata.Material.*;

/** Cross sections of the old supply road. Distances, including the curves, are independent
 * of chunk visitation order. The line stays clear of the next avenue and tower apron. */
final class JourneyRoad {
    private JourneyRoad() {}

    static void section(Material[] out, long seed, int metre, int lateral, int x, int z) {
        int sector = metre / 384, t = metre % 384;
        long key = hash(seed, sector / 2, 1541);
        int style = Math.floorMod((int) key + (sector & 1) * 2, 5);
        int room = Math.min(t, 383 - t);
        room = Math.min(room, Math.abs(Math.abs(x) - X - (Math.abs(z) - Z)) - lateral - 104);
        room = Math.min(room, Math.abs(x) - (z >= 0 ? 44 : 72));
        for (Stop stop : at(seed).stops) room = Math.min(room, Math.abs(delta(metre, stop.metre())) - 120);
        // Shallow S bends return to the centre line at every station, corner and junction.
        double fade = Math.min(1.0, Math.max(0, room) / 84.0);
        int turn = (int) Math.round(14 * fade * Math.sin(t * Math.PI / 192) * ((key & 8) == 0 ? 1 : -1));
        int d = lateral - turn, a = Math.abs(d);
        if (a > 56) return;
        int y = TOP;
        long wear = hash(seed ^ 142L, x >> 2, z >> 2);
        int clearance = Math.min(55, 12 + room / 2 + (int) (wear & 3));
        boolean gap = style == 1 && room > 20;
        boolean sky = style == 1 || style == 3;
        if (a <= clearance) {
            fill(out, y + 1, sky ? 1535 : y + 91, AIR);
            fill(out, y - 2, y, (wear & 7) == 0 ? CRACKED_STONE_BRICKS : STONE_BRICKS);
            if (gap) {
                // Look past the rails through the service deck, into the illuminated void below.
                fill(out, y - 68, y, AIR);
                if (a <= 6) {
                    fill(out, y - 4, y, POLISHED_BASALT);
                    if (a == 6) set(out, y - 3, SEA_LANTERN);
                }
                if (t % 64 < 7 && a <= 8) {
                    fill(out, y - 160, y - 4, GRAY_CONCRETE);
                    fill(out, y - 10, y - 5, POLISHED_BLACKSTONE);
                }
                if (a >= 15 && a <= 19 && t % 64 <= 4) {
                    int high = y + 63 - Math.abs(t / 64 - 3) * 9;
                    fill(out, y - 160, high, POLISHED_BASALT);
                    fill(out, high - 5, high - 3, EXPOSED_CUT_COPPER);
                    set(out, high + 1, SEA_LANTERN);
                }
                if (a < 15 && a >= 6 && Math.abs(t % 64 - 2) <= 1 && room > 26) {
                    int h = y + 1 + (a - 6) * 3;
                    fill(out, h, h + 3, CYAN_TERRACOTTA);
                }
            } else if (style == 0 && room > 8 && a <= 10) {
                // Covered cuttings punctuated by maintenance lights.
                int h = y + 12 - Math.max(0, a - 5);
                fill(out, h, h + 2, DEEPSLATE_TILES);
                if (a >= 9 && !(t % 48 < 11 && d > 0)) fill(out, y + 1, h, CYAN_TERRACOTTA);
                if (a == 7 || a == 8) set(out, h - 1, t % 22 < 4 ? OCHRE_FROGLIGHT : POLISHED_BASALT);
                if (a == 4) fill(out, h - 2, h - 1, t % 8 == 0 ? IRON_BLOCK : WEATHERED_COPPER);
            } else if (style == 2 && a > 8 && room > 27) {
                // An old culvert with a narrow strip of still water under the return pipes.
                if (a >= 12 && a <= 18 && room > 30 && t > 32 && t < 351) {
                    set(out, y, WATER);
                    set(out, y - 1, (t % 16 == 0 && a == 15) ? SEA_LANTERN : DEEPSLATE_TILES);
                }
                if (a >= 10 && a <= 20 && t % 32 < 2) {
                    if (a == 10 || a == 20) fill(out, y + 1, y + 14, POLISHED_BASALT);
                    fill(out, y + 13, y + 14, POLISHED_BASALT);
                }
                if (a >= 11 && a <= 19 && a % 4 != 2)
                    fill(out, y + 15, y + 17, t % 13 == 0 ? GRAY_CONCRETE : WEATHERED_COPPER);
            } else if (style == 3 && a > 6) {
                int drift = (int) Math.max(0, Math.min(a / 5 - 1, terrainNoise(seed, x, z, 19) * 7 + 1));
                fill(out, y + 1, y + drift, SNOW_BLOCK);
                if ((wear & 15) != 0) set(out, y + drift + 1, SNOW);
                int u = Math.abs(a - 31), v = Math.abs(t % 96 - 48);
                if (u * u + v * v <= 42 && room > 84) {
                    int high = y + (d > 0 ? 37 : 73);
                    fill(out, y + 1, high, u * u + v * v < 20 ? AIR : LIGHT_GRAY_CONCRETE);
                    if (u * u + v * v >= 20) {
                        fill(out, high - 11, high - 8, BROWN_TERRACOTTA);
                        fill(out, high - 3, high, BROWN_TERRACOTTA);
                    }
                }
            } else if (style == 4 && room > 25) {
                int rib = Math.abs(t % 36 - 18);
                if (rib <= 3 && a >= 11 && a < 16) {
                    int height = d < 0 || t / 36 % 3 != 0 ? 84 : 17 + (int) (wear & 15);
                    fill(out, y + 1, y + height, SMOOTH_STONE);
                    fill(out, y + 4, y + 8, POLISHED_BASALT);
                }
                if (rib <= 2 && a <= 11 && t / 36 % 3 != 0) {
                    int h = y + 71 - a * a / 5;
                    fill(out, h, h + 8, POLISHED_BASALT);
                    if (a == 0 && rib == 0) {
                        fill(out, y + 19, h, CHAIN);
                        fill(out, y + 16, y + 18, OCHRE_FROGLIGHT);
                    }
                }
            }
        }
        if (a <= 5) pave(out, metre, d, false, gap);
    }

    static void pave(Material[] out, int metre, int d, boolean open, boolean bridge) {
        int a = Math.abs(d);
        fill(out, TOP - 2, TOP, POLISHED_ANDESITE);
        fill(out, TOP + 1, TOP + 6, AIR);
        if (d == 0 && metre % 11 < 4) set(out, TOP, WHITE_TERRACOTTA);
        if (a == 4) set(out, TOP, metre % 16 == 0 ? SEA_LANTERN : WEATHERED_COPPER);
        if (a == 5 && !open) {
            if (bridge) set(out, TOP + 1, IRON_BARS);
            if (metre % 32 == 0) mast(out, TOP, metre, d > 0 ? OCHRE_FROGLIGHT : SEA_LANTERN);
        }
    }

    static void mast(Material[] out, int y, int metre, Material light) {
        int h = y + (metre == 0 ? 11 : 4);
        fill(out, y + 1, h - 1, POLISHED_BASALT);
        fill(out, h, h + (metre == 0 ? 2 : 0), light);
        set(out, h + (metre == 0 ? 3 : 1), EXPOSED_CUT_COPPER);
    }
}
