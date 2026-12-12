package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** Cross-sections between the occupied walks. Preserve a level vehicle lane,
 * but vary its alignment, the shelter overhead and how far one can see sideways. */
final class RoadSection {
    private RoadSection() {}

    static void draw(Material[] out, Roadside.Span span, int s, int u, int y) {
        int d = Math.abs(u), a = Math.abs(s);
        long key = span.key();
        long patch = hash(key, s >> 2, u >> 2);
        switch (span.kind()) {
            case DIVERSION -> bypass(out, span, s, u, y);
            case RELAY -> gallery(out, key, s, u, y);
            case MUSIC -> {
                if (d > 11 || a > 36) return;
                fill(out, y + 1, y + 27, AIR);
                if (d >= 3) set(out, y, d == 3 ? OXIDE_BEAM : RIVET_PLATE);
                if (d <= 2 && s % 5 == 0 && a <= 27) {
                    // One key per transverse sleeper, so driving down the middle plays once.
                    if (d == 0 && !out[y + 64].name().startsWith("WAY_")) set(out, y, CHIME_PLATE);
                    if (d == 1) set(out, y, u < 0 ? OXIDE_BEAM : RIVET_PLATE);
                }
                if (s % 5 == 0 && a <= 30) {
                    int rise = 12 + Math.floorMod(hash(key, s, 527), 12);
                    if (d == 9) fill(out, y + 1, y + rise, OXIDE_BEAM);
                    if (d <= 9) set(out, y + rise, RIVET_PLATE);
                    if (d >= 5 && d < 9) {
                        int bottom = y + 3 + Math.floorMod(hash(key, s, u), 7);
                        fill(out, bottom, y + rise - 2, d == 5 ? WEATHERED_COPPER : POLISHED_BASALT);
                        set(out, y + rise - 1, CHAIN);
                        set(out, bottom, d == 5 ? CAGED_LAMP : OXIDE_BEAM);
                    }
                }
            }
            case WINDOW -> {
                if (a > 35) return;
                fill(out, y + 1, y + 68, AIR);
                if (d > 3) set(out, y, d == 4 ? RIVET_PLATE : POLISHED_ANDESITE);
                // The outer maintenance walk looks into a forest of counterweights.
                if (u > 7 && a < 31) {
                    fill(out, y - 15, y - 15, DEEPSLATE_TILES);
                    fill(out, y - 14, y, AIR);
                    if (u == 8) set(out, y + 1, IRON_BARS);
                    if (u == 8) set(out, y, OXIDE_BEAM);
                    if (u >= 13 && u <= 18 && Math.floorMod(s + 32, 12) < 5) {
                        int bottom = y - 12 + Math.floorMod(hash(key, (s + 32) / 12, 11), 29);
                        fill(out, bottom, bottom + 18, CYAN_TERRACOTTA);
                        fill(out, bottom + 2, bottom + 3, OXIDE_BEAM);
                        fill(out, bottom + 15, bottom + 16, RIVET_PLATE);
                        if (u == 13 && (s + 32) % 12 == 2) set(out, bottom + 5, CAGED_LAMP);
                        if ((u == 14 || u == 17) && (s + 32) % 12 == 2)
                            fill(out, bottom + 19, y + 65, POLISHED_BASALT);
                    }
                    if (u > 10 && u <= 20) fill(out, y + 65, y + 68, DEEPSLATE_TILES);
                    if (u >= 21) fill(out, y - 15, y + 68, u == 21 ? TUFF : GRAY_CONCRETE);
                    if (u == 11 && s % 7 == 0) set(out, y - 12, SEA_LANTERN);
                }
                if (u == -7 || u == 6 && (a > 24 || s % 14 == 0)) {
                    fill(out, y + 1, y + 11, RIVET_PLATE);
                    set(out, y + 2, u == 6 ? OXIDE_BEAM : (s % 12 == 0 ? CAGED_LAMP : RIVET_PLATE));
                }
                if (u >= -8 && u <= 6) {
                    int height = a <= 22 ? 12 : 7;
                    fill(out, y + height, y + height + 2, (patch & 3) == 0 ? TUFF : GRAY_CONCRETE);
                }
                if (u == 5 && (s == 9 || s == 11)) set(out, y + 1, REST_SEAT);
            }
            case SILENCE -> {
                // Some of the best long views are the empty ones.
                if (a > 35 || d > 19) return;
                fill(out, y + 1, y + 69, AIR);
                if (d >= 3) {
                    set(out, y, (patch & 3) == 0 ? TUFF : POLISHED_ANDESITE);
                    if (d > 6 && span.level() >= 7 && (patch & 3) != 0) set(out, y + 1, SNOW);
                }
                if (u == -6 && a == 21) {
                    fill(out, y + 1, y + 19, OXIDE_BEAM);
                    set(out, y + 15, CAGED_LAMP);
                }
                if (u == -6 && a < 21) set(out, y + 13 + s * s / 80, IRON_BARS);
            }
            default -> throw new IllegalStateException("Occupied walk");
        }
    }

    private static void bypass(Material[] out, Roadside.Span span, int s, int u, int y) {
        int a = Math.abs(s), offset = span.shift(s);
        int d = Math.abs(u - offset);
        Material old = out[y + 64];
        fill(out, y + 1, y + 61, AIR);
        // A stepped tear exposes the old ducts below. Its service lane is the sound edge.
        int end = 12 + Math.floorMod(hash(span.key(), u >> 1, s < 0 ? 1 : 2), 6);
        boolean tear = u < offset && u >= -18 && a <= end + Math.max(0, -u) / 3;
        if (tear) {
            fill(out, y - 15, y - 15, POLISHED_BASALT);
            fill(out, y - 14, y, AIR);
            if (u == -6 || u == -5 || u == 1)
                fill(out, y - 9, y - 8, s % 8 == 0 ? RIVET_PLATE : WEATHERED_COPPER);
            if (u == -3 && a % 9 == 1) set(out, y - 14, SEA_LANTERN);
        } else if (d > 4) {
            set(out, y, (hash(span.key(), s >> 1, u >> 1) & 7) < 2 ? CRACKED_STONE_BRICKS : TUFF);
        }
        if (d <= 4) {
            fill(out, y - 3, y, d == 4 ? OXIDE_BEAM : d == 3 ? RIVET_PLATE : POLISHED_ANDESITE);
            if (d == 0) {
                Material arrow = span.dx() == 0 ? span.dz() < 0 ? WAY_NORTH : WAY_SOUTH :
                        span.dx() < 0 ? WAY_WEST : WAY_EAST;
                if (s % 12 == 0 || offset == 0 && old == arrow) set(out, y, arrow);
                else if (a <= 30) set(out, y, EXPOSED_CUT_COPPER);
            }
            if (d == 3 && s % 4 == 0) set(out, y, CAGED_LAMP);
            if (d == 4 && a <= 30) set(out, y + 1, IRON_BARS);
        }
        // Bright end caps block the abandoned alignment well before the missing floor.
        if (a == 20 && u >= -5 && u <= 0) {
            fill(out, y + 1, y + 2, OXIDE_BEAM);
            set(out, y + 2, u % 3 == 0 ? CAGED_LAMP : RIVET_PLATE);
        }
        if (u >= -20 && u <= -17 && a >= 25 && a < 29) {
            fill(out, y - 3, y + 55, POLISHED_BASALT);
            fill(out, y + 19, y + 21, OXIDE_BEAM);
        }
        if (u >= -20 && u <= -17 && a < 29) fill(out, y + 52, y + 55, DEEPSLATE_TILES);
        if (u == -18 && a < 23 && s % 4 == 0)
            fill(out, y + 6 + Math.floorMod(hash(span.key(), s, 2), 25), y + 51, CHAIN);
    }

    private static void gallery(Material[] out, long key, int s, int u, int y) {
        int d = Math.abs(u), a = Math.abs(s);
        if (a > 36 || d > 19) return;
        fill(out, y + 1, y + 42, AIR);
        if (d >= 3) set(out, y, d == 3 ? DRAIN_GRATE : POLISHED_ANDESITE);
        // The gallery narrows before the reveal. A row of dead lamps leads to a room
        // beyond the slits. One flywheel at each mouth wakes them in sequence.
        int h = 7 + Math.min(4, (36 - a) / 4);
        if (d <= 7) {
            fill(out, y + h, y + h + 3, s % 6 == 0 ? RIVET_PLATE : DEEPSLATE_TILES);
            if (d == 6 || d == 7) {
                if (u < 0 || a > 25 || a % 6 <= 1)
                    fill(out, y + 1, y + h, u > 0 && s % 6 == 0 ? OXIDE_BEAM : CYAN_TERRACOTTA);
                else fill(out, y + 6, y + h, POLISHED_BASALT);
            }
        }
        if (u == 4) {
            set(out, y + 1, OXIDE_BEAM);
            if (a == 34 || a <= 30 && s % 6 == 0) {
                if (a == 34) set(out, y + 3, CAGED_LAMP);
                set(out, y + 2, a == 34 ? DYNAMO : RELAY_LAMP);
            } else if (a <= 25 && a % 6 > 1) set(out, y + 1, AIR);
        }
        if (u == 5 && a <= 25 && a % 6 <= 1) fill(out, y + 1, y + 3, RIVET_PLATE);
        if (u == -5 && (a == 29 || a == 1)) set(out, y + 2, CAGED_LAMP);
        if (u >= 8 && u <= 18 && a <= 28) {
            if (u == 18 || a == 28) {
                fill(out, y + 1, y + 34, GRAY_CONCRETE);
                if (a <= 22 && s % 8 == 0) fill(out, y + 8, y + 23, WEATHERED_COPPER);
            }
            if (u == 14 && a <= 19) {
                fill(out, y + 3, y + 5, s % 8 == 0 ? OXIDE_BEAM : WEATHERED_COPPER);
                if (s % 8 == 0) fill(out, y + 1, y + 2, RIVET_PLATE);
            }
            if (u == 12 && (s == -1 || s == 1)) set(out, y + 1, REST_SEAT);
            if (u == 11 && a == 0) set(out, y + 1, CAGED_LAMP);
            if (u == 10 && a <= 24) {
                set(out, y, s % 6 == 0 ? DRAIN_GRATE : RIVET_PLATE);
                set(out, y - 1, (hash(key, s, u) & 1) == 0 ? SEA_LANTERN : DEEPSLATE_TILES);
            }
        }
    }
}
