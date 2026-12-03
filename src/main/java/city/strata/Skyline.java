package city.strata;

import java.util.Arrays;

import static city.strata.Material.*;

/** Eroded civil works whose cross-sections are part of the terrain itself. */
final class Skyline {
    private Skyline() {}

    static void decorate(long seed, int x, int z, int level, int floor, Material[] out) {
        int dx = ((x + 128) & 255) - 128;
        int dz = ((z + 128) & 255) - 128;
        if (dx * dx + dz * dz <= 23 * 23 || dx >= 30 && dx <= 84 && Math.abs(dz) <= 20) return;

        long region = mix(seed ^ (x - dx) * 0x632be59bd9b4e019L
                ^ (z - dz) * 0xc2b2ae3d27d4eb4fL ^ level * 0x9e3779b97f4a7c15L);
        int along = (region & 1) == 0 ? dx : dz;
        int across = (region & 1) == 0 ? dz : dx;
        if ((region & 2) == 0) along = -along;
        if ((region & 4) == 0) across = -across;

        // Respect the terrace beneath each column. All geometry remains below the
        // next inhabited foundation, even at its thinnest exposed lower lip.
        int base = floor + 64;
        boolean upper = level >= 7;
        boolean industrial = !upper && (x == dx && z == dz || bits(region, 58, 3) < 2);
        escarpment(out, base, along, across, region, upper, industrial ? level : 0);
        if (upper || bits(region, 53, 3) != 0)
            embankment(out, base, along, across, region, upper, industrial ? level : 0);
        if (Math.abs(dx) <= 5 || Math.abs(dz) <= 5) {
            Arrays.fill(out, base + 1, base + 7, AIR);
        }
    }

    private static void escarpment(Material[] out, int base, int s, int t, long region, boolean upper,
                                   int industrialTier) {
        int reach = 81 + bits(region, 7, 31);
        int end = reach - Math.abs(s - (bits(region, 17, 15) - 8));
        if (end < 0) return;

        // A bent retaining wall. One face is terraced; the other has a pronounced
        // overhanging lip and broad load-bearing abutments slanting into the deck.
        int axis = -47 - bits(region, 22, 15)
                + Math.floorDiv(s, 5) + Math.max(0, s - 24) / 5;
        int cross = t - axis;
        int back = 23 + Math.max(0, 38 - Math.abs(s + 23)) / 5;
        int foot = 22 + Math.min(12, Math.max(0, 28 - Math.abs(s - 8)) / 2);
        boolean pipe = cross >= foot + 1 && cross <= foot + 4 && s >= -68 && s <= 72;
        if (cross < -back - 6 || cross > foot + 4) return;
        if (pipe) {
            serviceMain(out, base, s, cross - foot);
            return;
        }

        int phase = bits(region, 34, 31);
        int ribPos = Math.floorMod(s + phase, 29);
        int rib = Math.min(ribPos, 29 - ribPos);
        int ribWidth = Math.max(0, 7 - rib);
        int crownCenter = bits(region, 12, 31) - 30;
        int crownHeight = Math.max(0, 46 - Math.abs(s - crownCenter)) / 5 * 5;
        int summit = Math.min(103, 57 + crownHeight + bits(region, 48, 7));
        if (!upper) summit = Math.min(summit, 43 + bits(region, 52, 15));
        // Broad, offset terraces also break the crest and give it a receding profile.
        int top = summit;
        if (cross < -4) {
            int bench = (-cross - 4) / 5;
            top -= bench * (8 + bits(region, 40, 3));
        } else if (cross > 6) {
            int retreat = Math.max(0, cross - 6 - ribWidth);
            top -= (retreat / 5) * 12;
        }
        top = Math.min(top, 13 + end * 3);
        if (cross < -back || cross > foot || top < 2) return;
        if (cross > foot - 3) top = Math.min(top, 5 + ribWidth * 2);
        int station = s - (bits(region, 18, 31) - 16);
        if (industrialTier != 0 && Math.abs(station) < 49 + bits(region, 29, 15)) {
            industrialSection(out, base, station, cross, top, industrialTier, region);
            return;
        }
        // Several adjoining roof widths share the same retaining wall. Quantizing
        // their absolute elevation keeps a roof horizontal across a sloping deck.
        int bayWidth = 5 + bits(region, 54, 3);
        int bay = Math.floorMod(s + phase, bayWidth);
        int roofSpan = Math.floorDiv(s + phase, bayWidth * 3);
        if (upper && top > 46) {
            top -= Math.floorMod(roofSpan + (cross < -6 ? 1 : 0), 3) * 3;
            top -= Math.floorMod(base + top, 4);
        }
        // Two non-identical vaults flank a wider opening for the district's axial route.
        int central = Math.abs(s);
        int west = Math.abs(s + 43 + bits(region, 28, 15));
        int east = Math.abs(s - 40 - bits(region, 38, 15));
        int arch = Math.max(36 - Math.max(0, central - 6) * 3,
                Math.max(27 - Math.max(0, west - 4) * 3, 20 - Math.max(0, east - 5) * 2));
        int first = Math.max(1, arch + 1);
        if (first > top) return;
        int fracture = (region & 32) == 0 ? -32 - bits(region, 32, 15) : 31 + bits(region, 32, 15);
        int breakDepth = 6 + bits(region, 16, 7);
        int streak = Math.floorMod(s + phase + (cross >> 2), 37);
        Material shell = streak <= 2 ? CYAN_TERRACOTTA : (region & 256) == 0 ? GRAY_CONCRETE : POLISHED_ANDESITE;

        for (int h = first; h <= top; h++) {
            // An inhabited void runs lengthwise inside the concrete. Wide cuts in
            // its river-facing skin reveal the floor and the black rear wall.
            boolean gallery = h >= 33 && h <= 41 && cross > -5 && cross < 8;
            boolean mouth = h >= 34 && h <= 40 && cross >= 8 && rib > 4;
            if (gallery || mouth) continue;

            // A diagonal collapse goes all the way through the crest. The original
            // ring beam and pieces of the internal frame survive inside the scar.
            int fault = Math.abs(s - fracture - (h - 34) / 4 + cross / 8);
            int lost = breakDepth + (upper ? Math.max(0, h - 48) / 9 : 0);
            if (h >= 20 && fault < lost) {
                boolean edgeBeam = Math.abs(cross) == 4;
                boolean truss = edgeBeam && (rib <= 1 || (h + s) % 17 == 0 || (h - s) % 17 == 0);
                if (truss) out[base + h] = POLISHED_BASALT;
                else if (h == 32 && cross >= -6 && cross <= 11) out[base + h] = DEEPSLATE_TILES;
                continue;
            }
            // Cut habitable floors into the ridge itself. Through the missing
            // end walls the same floors and rows of windows open onto the scar.
            int storey = Math.floorMod(base + h + phase, 8);
            if (upper && h >= 46 && h < top - 1 && storey >= 2 && storey <= 6) {
                boolean room = cross > -11 && cross < 5 && bay != 0;
                boolean window = bay >= 2 && bay < bayWidth - 1 && storey <= 5;
                if (room || window) continue;
            }
            Material block = shell;
            if (h <= 4) block = TUFF;
            if (h == 16 || h == 32 || h == 44 || h == top - 2) block = DEEPSLATE_TILES;
            if (rib <= 1 && cross > 4) block = POLISHED_BASALT;
            if (h == top) block = streak < 4 || (upper && fault <= lost + 2)
                    ? CRACKED_STONE_BRICKS : STONE_BRICKS;
            if (cross == -5 && h >= 33 && h <= 41) block = POLISHED_BLACKSTONE;
            out[base + h] = block;
        }
        // Remnants of the service railing on the rear terraces.
        if (cross < -22 && top > 8 && rib <= 2) {
            out[base + top + 1] = POLISHED_BASALT;
            out[base + top + 2] = IRON_BARS;
        }
    }

    /** Working sections cut into the same retaining ridge along a run of adjacent bays. */
    private static void industrialSection(Material[] out, int base, int s, int depth, int top,
                                          int tier, long region) {
        int pitch = 30 + bits(region, 46, 7);
        int offset = Math.floorMod(s + pitch / 2, pitch) - pitch / 2;
        int fromCenter = Math.abs(offset);
        for (int h = 1; h <= top; h++) {
            Material block = h <= 3 ? TUFF : GRAY_CONCRETE;
            switch (tier) {
                case 1 -> {
                    // Open catch basins: stepped sides descend to a dark inlet,
                    // with transverse walls between basins and an outer spillway.
                    int basinFloor = 6 + Math.max(0, Math.abs(depth + 4) - 3) / 3 * 4;
                    if (fromCenter < pitch / 2 - 2 && depth > -19 && h > basinFloor) continue;
                    if (depth > 8 && fromCenter <= 5 && h >= 4) continue;
                    if (h == basinFloor) block = CYAN_TERRACOTTA;
                    if (depth > -6 && depth < 0 && h == 6 && fromCenter <= 6) block = IRON_BARS;
                }
                case 2 -> {
                    // Deep slots between cooling fins expose a common back wall.
                    int fin = Math.floorMod(s, 7 + bits(region, 39, 3));
                    boolean header = h >= 15 && h <= 18 || h >= 33 && h <= 36;
                    if (depth > -10 && h >= 6 && !header && fin > 2) continue;
                    if (depth > -10 && h >= 6) block = header ? BROWN_TERRACOTTA : WEATHERED_COPPER;
                }
                case 3 -> {
                    // Loading bays share a raised quay, a deep recess and a projecting upper floor.
                    int soffit = 29 - Math.max(0, fromCenter - 9);
                    if (depth > -14 && fromCenter < pitch / 2 - 2 && h > 3 && h < soffit) continue;
                    if (depth > 4 && h > soffit + 5) continue;
                    if (h == 3 || h == soffit) block = SMOOTH_STONE;
                }
                case 4 -> {
                    // Round storage cells share the back of the ridge. Missing
                    // panels expose a hollow core between the hopper and roof.
                    int radial = offset * offset + (depth + 2) * (depth + 2);
                    int radius = pitch / 2 - 2;
                    if (depth > -13 && h > 4) {
                        if (radial > radius * radius) continue;
                        if (radial < (radius - 2) * (radius - 2) && h > 7 && h < 40) continue;
                        if (depth > 0 && offset > 1 && offset < 9 && h > 11 && h < 30) continue;
                        block = h % 11 < 2 ? POLISHED_BASALT : LIGHT_GRAY_CONCRETE;
                    }
                }
                case 5 -> {
                    // Broad, sloping baffles traverse the full depth of each air intake.
                    if (depth > -14 && fromCenter < pitch / 2 - 2 && h > 5 && h < 44) {
                        if (Math.floorMod(h + Math.floorDiv(depth, 2), 10) >= 2) continue;
                        block = POLISHED_ANDESITE;
                    }
                }
                case 6 -> {
                    // An open switch hall: deep dividing walls, raised plinths
                    // and ribbed columns connected by a single overhead bus.
                    if (depth > -14 && fromCenter < pitch / 2 - 2 && h > 4) {
                        boolean bus = h >= 31 && h <= 33 && Math.abs(depth) <= 2;
                        int radius = h < 9 ? 6 : h % 4 == 0 ? 4 : 2;
                        boolean stack = h <= 31 && fromCenter <= radius && Math.abs(depth) <= radius;
                        if (!bus && !stack) continue;
                        block = bus ? EXPOSED_CUT_COPPER : h < 9 ? DEEPSLATE_TILES : WHITE_TERRACOTTA;
                    }
                }
                default -> throw new IllegalArgumentException("Unexpected industrial tier " + tier);
            }
            out[base + h] = block;
        }
    }

    private static void serviceMain(Material[] out, int base, int s, int k) {
        // A three-block pipe on brackets, with a downpipe at one surviving end.
        // Preserve walking clearance where it crosses the main avenue.
        int h = 12 + Math.max(0, s - 31) / 8;
        boolean collar = Math.floorMod(s + 2, 13) <= 1;
        if (k <= 3 || collar) {
            out[base + h] = collar ? POLISHED_BASALT : BROWN_TERRACOTTA;
            if (k == 2 || collar) {
                out[base + h - 1] = BROWN_TERRACOTTA;
                out[base + h + 1] = collar ? DEEPSLATE_TILES : EXPOSED_CUT_COPPER;
            }
        }
        if (Math.abs(s) > 8 && ((s + 64) % 27 == 0 || s == 71) && k == 2) {
            Arrays.fill(out, base + 1, base + h, s == 71 ? BROWN_TERRACOTTA : POLISHED_BASALT);
        }
    }

    private static void embankment(Material[] out, int base, int s, int t, long region, boolean upper,
                                   int industrialTier) {
        // On the opposite bank a partially buried causeway splits into two terraces.
        // An oblique machine trench interrupts the mass, leaving a high bridge overhead.
        int offset = 31 + bits(region, 46, 15);
        int axis = offset + (s + 28) / 4 - Math.max(0, s + 12) / 2;
        int cross = t - axis;
        int halfWidth = 15 + Math.max(0, 47 - Math.abs(s + 25)) / 3;
        int end = 74 + bits(region, 50, 15) - Math.abs(s + 12);
        if (end < 0 || Math.abs(cross) > halfWidth) return;

        int crest = Math.min(44 + bits(region, 24, 7), 4 + Math.max(0, s + 78) / 2);
        if (!upper) crest = Math.min(crest, 16 + bits(region, 56, 7));
        int rise = Math.min(crest, Math.min(end + 4, (halfWidth - Math.abs(cross) + 1) * 3));
        if (cross < -3) rise -= (Math.abs(cross + 3) / 4) * 2;
        if (cross > 6) rise -= Math.max(0, cross - 6) / 3;
        if (rise < 1) return;
        if (industrialTier != 0 && Math.abs(s + 7) < 48) {
            int station = Math.floorMod(s + bits(region, 44, 15), 32);
            // These profiles stay within the existing bank, leaving the gap
            // between heavy works open to the sky above the district street.
            int bankDepth = switch (industrialTier) {
                case 1 -> 2 + Math.abs(cross - 3) / 3 * 3;
                case 2 -> station % 8 < 3 ? rise : 4 + Math.abs(cross) / 2;
                case 3 -> cross < 2 && station < 25 ? 4 : rise;
                case 4 -> 8 + Math.max(0, 12 - Math.abs(station - 16));
                case 5 -> 5 + Math.floorMod(cross + s / 5, 14);
                case 6 -> station < 6 ? rise : 4 + Math.abs(cross) / 3;
                default -> throw new IllegalArgumentException("Unexpected industrial tier " + industrialTier);
            };
            rise = Math.min(rise, bankDepth);
        }
        // The low roof grows continuously from this causeway. It leaves a
        // walkable street beneath it and a lower foreground for the high ridge.
        if (upper && rise >= 16) rise -= Math.floorMod(base + rise, 4);
        int ravine = Math.abs(s + 19 + cross / 2);
        int span = 9 + bits(region, 10, 3);
        boolean breach = ravine < span;
        boolean axial = Math.abs(s) <= 5 || Math.abs(t) <= 5;
        int bay = Math.floorMod(s + bits(region, 44, 15), 23);
        int first = axial ? 15 : 1;
        for (int h = first; h <= rise; h++) {
            boolean street = Math.abs(cross) <= 2 || cross < 0 && bay >= 6 && bay <= 13;
            if (street && h <= 5) continue;
            if (breach && h < 23 + Math.max(0, span - ravine - 2) && Math.abs(cross) > 2) continue;
            if (breach && Math.abs(cross) <= 2 && h < 22) continue;
            if (cross < 1 && cross >= -10 && h >= 8 && h <= 13 && bay > 3) continue;
            if (upper && h >= 16 && h < rise - 1) {
                int course = Math.floorMod(base + h, 7);
                if (course >= 2 && course <= 4 && Math.floorMod(bay, 6) >= 2) continue;
            }
            Material block = (h < 5 || bay < 2) ? POLISHED_BASALT : CYAN_TERRACOTTA;
            if (h == rise) block = (bay < 3 || breach) ? CRACKED_STONE_BRICKS : SMOOTH_STONE;
            else if ((h + 1) % 12 < 2) block = DEEPSLATE_TILES;
            else if (breach) block = GRAY_CONCRETE;
            out[base + h] = block;
        }
    }

    private static int bits(long state, int shift, int mask) {
        return (int) (state >>> shift) & mask;
    }

    private static long mix(long v) {
        v = (v ^ (v >>> 30)) * 0xbf58476d1ce4e5b9L;
        v = (v ^ (v >>> 27)) * 0x94d049bb133111ebL;
        return v ^ (v >>> 31);
    }
}
