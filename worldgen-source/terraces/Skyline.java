package city.strata.terraces;

import city.strata.Material;

import java.util.Arrays;

import static city.strata.Material.*;

/** Eroded civil works whose cross-sections are part of the terrain itself. */
final class Skyline {
    private Skyline() {}

    static void decorate(long seed, int x, int z, int level, int floor, Material[] out) {
        int dx = ((x + 128) & 255) - 128;
        int dz = ((z + 128) & 255) - 128;
        if (dx * dx + dz * dz <= 23 * 23) return;

        long region = mix(seed ^ (x - dx) * 0x632be59bd9b4e019L
                ^ (z - dz) * 0xc2b2ae3d27d4eb4fL ^ level * 0x9e3779b97f4a7c15L);
        int along = (region & 1) == 0 ? dx : dz;
        int across = (region & 1) == 0 ? dz : dx;
        if ((region & 2) == 0) along = -along;
        if ((region & 4) == 0) across = -across;

        // Respect the terrace beneath each column. All geometry remains below the
        // next inhabited foundation, even at its thinnest exposed lower lip.
        int base = floor + 64;
        escarpment(out, base, along, across, region);
        embankment(out, base, along, across, region);
        if (Math.abs(dx) <= 5 || Math.abs(dz) <= 5) {
            Arrays.fill(out, base + 1, base + 7, AIR);
        }
    }

    private static void escarpment(Material[] out, int base, int s, int t, long region) {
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
            if (h >= 20 && fault < breakDepth) {
                boolean edgeBeam = Math.abs(cross) == 4;
                boolean truss = edgeBeam && (rib <= 1 || (h + s) % 17 == 0 || (h - s) % 17 == 0);
                if (truss) out[base + h] = POLISHED_BASALT;
                else if (h == 32 && cross >= -6 && cross <= 11) out[base + h] = DEEPSLATE_TILES;
                continue;
            }
            Material block = shell;
            if (h <= 4) block = TUFF;
            if (h == 16 || h == 32 || h == 44 || h == top - 2) block = DEEPSLATE_TILES;
            if (rib <= 1 && cross > 4) block = POLISHED_BASALT;
            if (h == top) block = streak < 4 ? CRACKED_STONE_BRICKS : STONE_BRICKS;
            if (cross == -5 && h >= 33 && h <= 41) block = POLISHED_BLACKSTONE;
            out[base + h] = block;
        }
        // Remnants of the service railing on the rear terraces.
        if (cross < -22 && top > 8 && rib <= 2) {
            out[base + top + 1] = POLISHED_BASALT;
            out[base + top + 2] = IRON_BARS;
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

    private static void embankment(Material[] out, int base, int s, int t, long region) {
        // On the opposite bank a partially buried causeway splits into two terraces.
        // An oblique machine trench interrupts the mass, leaving a high bridge overhead.
        int offset = 31 + bits(region, 46, 15);
        int axis = offset + (s + 28) / 4 - Math.max(0, s + 12) / 2;
        int cross = t - axis;
        int halfWidth = 15 + Math.max(0, 47 - Math.abs(s + 25)) / 3;
        int end = 74 + bits(region, 50, 15) - Math.abs(s + 12);
        if (end < 0 || Math.abs(cross) > halfWidth) return;

        int crest = Math.min(44 + bits(region, 24, 7), 4 + Math.max(0, s + 78) / 2);
        int rise = Math.min(crest, Math.min(end + 4, (halfWidth - Math.abs(cross) + 1) * 3));
        if (cross < -3) rise -= (Math.abs(cross + 3) / 4) * 2;
        if (cross > 6) rise -= Math.max(0, cross - 6) / 3;
        if (rise < 1) return;
        int ravine = Math.abs(s + 19 + cross / 2);
        int span = 9 + bits(region, 10, 3);
        boolean breach = ravine < span;
        boolean axial = Math.abs(s) <= 5 || Math.abs(t) <= 5;
        int bay = Math.floorMod(s + bits(region, 44, 15), 23);
        int first = axial ? 15 : 1;
        for (int h = first; h <= rise; h++) {
            if (breach && h < 23 + Math.max(0, span - ravine - 2) && Math.abs(cross) > 2) continue;
            if (breach && Math.abs(cross) <= 2 && h < 22) continue;
            if (cross < 1 && cross >= -10 && h >= 8 && h <= 13 && bay > 3) continue;
            Material block = (h < 5 || bay < 2) ? POLISHED_BASALT : CYAN_TERRACOTTA;
            if (h == rise) block = (bay < 3 || breach) ? CRACKED_STONE_BRICKS : TUFF;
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
