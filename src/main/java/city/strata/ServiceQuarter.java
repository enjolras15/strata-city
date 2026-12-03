package city.strata;

import java.util.Arrays;

import static city.strata.Material.*;

/** A service court hollowed out of the east shoulder of each foundation. */
final class ServiceQuarter {
    private ServiceQuarter() {}

    static void draw(long seed, int x, int z, int level, int deck, Material[] blocks) {
        if (x < 30 || x > 84 || Math.abs(z) > 20) return;
        // Array index of the gallery floor (deck - 24), with the world starting at Y=-64.
        int floor = deck - 24 + 64;
        int phase = (int) ((seed >>> (level * 3)) & 15);
        if (x < 36 && Math.abs(z) > 3 + (x - 30) * 3) return;

        boolean lip = x > 80 || Math.abs(z) >= 18;
        blocks[floor] = lip ? CRACKED_STONE_BRICKS : (x + phase) % 16 == 0 ? POLISHED_ANDESITE : STONE_BRICKS;
        Arrays.fill(blocks, floor + 1, floor + 17, AIR);

        // The court has a surviving roof at the west mouth, a stepped roof fracture,
        // and a deep open well east of it. The duct and the gallery share its broken rim.
        int westBreak = 49 + phase / 2 + Math.abs(z + 4) / 3;
        int edge = Math.min(x - westBreak, Math.min(83 - x, 17 - Math.abs(z + 1)));
        if (edge >= 0) {
            Arrays.fill(blocks, floor + 17, floor + 44, AIR);
            if (edge <= 2) {
                blocks[floor + 22] = POLISHED_BASALT;
                blocks[floor + 23] = GRAY_CONCRETE;
                blocks[floor + 24] = CRACKED_STONE_BRICKS;
            }
            if (edge > 2 && x == 61 + phase % 4 && z < 3) {
                blocks[floor + 21] = POLISHED_BASALT;
                if (z == -3 || z == -12) Arrays.fill(blocks, floor + 16, floor + 21, CHAIN);
            }
        } else if (x <= westBreak && z >= -6 && z <= 7 && x > 37) {
            // Cables hang from paired anchors, keeping the air above the pipe crown open.
            blocks[floor + 18] = DEEPSLATE_TILES;
            if (Math.floorMod(x + phase, 9) == 0 && (z == -5 || z == 5)) {
                Arrays.fill(blocks, floor + 15, floor + 18, CHAIN);
            }
        }

        if (z <= -7) plant(blocks, floor, x, z, level, phase);
        if (z >= 8 && x >= 39 && x <= 67) crewRoom(blocks, floor, x, z, phase);
        if (x >= 40 && x <= 79 && Math.abs(z) <= 6) mainPipe(blocks, floor, x, z, phase);
        if ((x == 39 || x == 80) && Math.abs(z) <= 2) blocks[floor + 1] = POLISHED_ANDESITE;
        catwalk(blocks, floor, x, z);
    }

    /** Usable inside and outside. The ring at the break folds down into an access ladder. */
    private static void mainPipe(Material[] b, int f, int x, int z, int phase) {
        int side = Math.abs(z);
        boolean ring = Math.floorMod(x + phase, 8) == 0 || x == 40 || x == 79;
        Material skin = (x + phase) / 11 % 4 == 0 ? BROWN_TERRACOTTA : CYAN_TERRACOTTA;
        Material rim = ring ? EXPOSED_CUT_COPPER : skin;
        if (side == 6) {
            if (ring) Arrays.fill(b, f + 5, f + 8, POLISHED_BASALT);
            return;
        }
        int half = side <= 2 ? 5 : side == 3 ? 4 : side == 4 ? 3 : 1;
        int bottom = f + 6 - half;
        int top = f + 6 + half;
        boolean breach = x >= 68 && x <= 73 + (z & 1) && z >= -1;
        if (side == 5) {
            if (!breach) Arrays.fill(b, bottom, top + 1, rim);
        } else {
            b[bottom] = rim;
            if (side <= 2) b[f + 2] = ring ? POLISHED_ANDESITE : DEEPSLATE_TILES;
            if (!breach) b[top] = rim;
            if (side == 4) {
                // Close the shoulders where the stepped circular shell changes width.
                b[bottom + 1] = rim;
                if (!breach) b[top - 1] = rim;
                if (!breach && (x + phase) % 9 == 3) b[f + 6] = SEA_LANTERN;
            }
        }
        if (ring && !breach && side <= 4) {
            b[top + 1] = POLISHED_BASALT;
            if (side == 4) Arrays.fill(b, f + 1, bottom, POLISHED_BASALT);
        }
        if (x == 70 && z == -1) Arrays.fill(b, f + 3, f + 13, POLISHED_ANDESITE);
        if (x == 70 && z == 0) Arrays.fill(b, f + 3, f + 13, LADDER_SOUTH);
    }

    private static void catwalk(Material[] b, int f, int x, int z) {
        boolean alongRoom = x >= 40 && x <= 77 && z >= 10 && z <= 13;
        boolean toCrown = (x >= 43 && x <= 45 || x >= 69 && x <= 72) && z >= 1 && z <= 11;
        if (!alongRoom && !toCrown) return;
        boolean aboveBore = z <= 4;
        b[f + 11] = aboveBore ? POLISHED_ANDESITE : DEEPSLATE_TILES;
        Arrays.fill(b, f + 12, f + 15, AIR);
        if (alongRoom && z == 13 && x < 74 && (x < 51 || x > 54)) b[f + 12] = IRON_BARS;
        if (z == 10 && x % 12 == 0 && x >= 69) Arrays.fill(b, f + 1, f + 11, POLISHED_BASALT);
        if (x == 42 && z == 10) Arrays.fill(b, f + 1, f + 13, MUD_BRICKS);
        if (x == 42 && z == 11) Arrays.fill(b, f + 1, f + 13, LADDER_SOUTH);
    }

    /** The retiring room is a pocket in the wall. Its roof is the return route. */
    private static void crewRoom(Material[] b, int f, int x, int z, int phase) {
        if (z > 19) return;
        boolean end = x == 39 || x == 67;
        boolean wall = end || z == 8 || z == 19;
        if (wall) {
            boolean doorway = end && z >= 10 && z <= 12;
            int sill = doorway ? 5 : 1;
            Arrays.fill(b, f + sill, f + 9, GRAY_CONCRETE);
            if ((z == 8 || z == 19) && x >= 46 && x <= 64 && (x + phase) % 7 < 5) {
                Arrays.fill(b, f + 3, f + 6, z == 19 ? TINTED_GLASS : AIR);
            }
            if (z == 8 && x >= 41 && x <= 44) {
                // A faded chevron across four panels points toward the hatch.
                b[f + 4 + Math.min(x - 41, 44 - x)] = WHITE_TERRACOTTA;
            }
            if ((x == 39 || x == 67) && z == 13) b[f + 4] = SEA_LANTERN;
        }
        b[f + 9] = STONE_BRICKS;
        if (z >= 16 && z <= 17 && !end && x >= 44 && x <= 62) {
            if ((x + phase) % 7 < 4) {
                b[f + 1] = SPRUCE_PLANKS;
                b[f + 2] = SMOOTH_STONE_SLAB;
            }
            if (x == 53 && z == 17) b[f + 3] = IRON_TRAPDOOR;
        }
        if (z == 18 && x >= 43 && x < 65 && (x + phase) % 9 == 0) b[f + 6] = SEA_LANTERN;
    }

    /** Industrial uses inferred for the lower tiers; each has a different silhouette. */
    private static void plant(Material[] b, int f, int x, int z, int level, int phase) {
        if (x < 39 || x > 82) return;
        if (z <= -18) {
            int height = 24 + 3 * Math.floorMod((x + phase) / 12 + level, 4);
            boolean pier = Math.floorMod(x + phase, 12) <= 2;
            if (z == -20 || pier) Arrays.fill(b, f + 1, f + height, pier ? TUFF : GRAY_CONCRETE);
            if (z == -20 && !pier) {
                // Actual openings into the adjoining foundation at the exposed break.
                Arrays.fill(b, f + 6, f + 10, AIR);
                if (x > 63 && level != 8) Arrays.fill(b, f + 18, f + 22, AIR);
            }
            b[f + height] = level == 8 ? SNOW_BLOCK : CRACKED_STONE_BRICKS;
            return;
        }
        int first = 43 + phase % 4;
        int station = x - first;
        if (station < 0 || station > 35) return;
        int radial = (station % 12 - 5) * (station % 12 - 5) + (z + 12) * (z + 12);
        switch (level) {
            case 0 -> {
                // The water is above the intact gallery floor and surrounded on all four sides.
                if (station <= 31 && z <= -8) {
                    boolean edge = station == 0 || station == 31 || z == -17 || z == -8;
                    Arrays.fill(b, f + 1, edge ? f + 4 : f + 3, edge ? POLISHED_ANDESITE : WATER);
                    int fromSpout = Math.abs(station % 10 - 5);
                    if (fromSpout <= 1 && station < 30 && z <= -12) {
                        // The inlet rises at the quay and turns out over the water.
                        if (z == -17) Arrays.fill(b, f + 4, f + 11, MUD_BRICKS);
                        Material joint = z == -16 || z == -12 ? POLISHED_BASALT : EXPOSED_CUT_COPPER;
                        Arrays.fill(b, f + 8, f + 11, joint);
                        if (z >= -14) {
                            Arrays.fill(b, f + 7, f + 9, POLISHED_BASALT);
                            if (z == -13 && fromSpout == 0) {
                                b[f + 8] = WATER;
                                Arrays.fill(b, f + 3, f + 8, FALLING_WATER);
                            }
                        }
                        if (z == -17 && fromSpout == 0) b[f + 6] = SEA_LANTERN;
                    }
                }
            }
            case 1 -> {
                // Closely spaced fins and upper/lower headers form parallel heat exchangers.
                if (z >= -15 && z <= -9 && station % 12 < 9) {
                    int h = (station & 1) == 0 ? 11 : 8;
                    Arrays.fill(b, f + 1, f + h, (station & 1) == 0 ? POLISHED_BASALT : MUD_BRICKS);
                    b[f + 11] = BROWN_TERRACOTTA;
                }
            }
            case 2 -> {
                if (z == -16 || z == -8) {
                    if (station % 15 <= 1) Arrays.fill(b, f + 1, f + 21, POLISHED_BASALT);
                    b[f + 20] = DEEPSLATE_TILES;
                }
                if (station % 15 == 0 && z >= -16 && z <= -8) {
                    b[f + 19] = POLISHED_BASALT;
                    if (z == -12) Arrays.fill(b, f + 8, f + 19, CHAIN);
                }
                if (station % 15 >= 4 && station % 15 <= 7 && z <= -11 && z >= -14) {
                    Arrays.fill(b, f + 1, f + 4, SPRUCE_PLANKS);
                    if (station % 15 == 5) b[f + 4] = IRON_TRAPDOOR;
                }
            }
            case 3 -> {
                if (radial <= 22) {
                    int h = 13 + station / 12 * 3;
                    if (radial >= 11) Arrays.fill(b, f + 1, f + h, CYAN_TERRACOTTA);
                    else Arrays.fill(b, f + 1, f + h - 2, WATER);
                    b[f + h] = WEATHERED_COPPER;
                    if (radial >= 11) b[f + h - 3] = BROWN_TERRACOTTA;
                }
            }
            case 4 -> {
                if (station % 11 <= 7 && z >= -16 && z <= -8) {
                    int h = 16 + station / 11 * 2;
                    boolean casing = station % 11 == 0 || station % 11 == 7 || z == -16;
                    if (casing) Arrays.fill(b, f + 1, f + h, POLISHED_ANDESITE);
                    if (z == -8 && station % 11 < 7) {
                        for (int y = 3; y < h; y += 3) b[f + y] = DEEPSLATE_TILES;
                    }
                    b[f + h] = GRAY_CONCRETE;
                }
            }
            case 5 -> {
                if (radial <= 8) {
                    Arrays.fill(b, f + 1, f + 9, POLISHED_BLACKSTONE);
                    for (int y = 3; y < 9; y += 2) b[f + y] = EXPOSED_CUT_COPPER;
                }
                if (z == -12) b[f + 10] = IRON_BARS;
            }
            case 6 -> {
                // A dense service maze narrows the sightline while the main bore stays accessible.
                if (z == -9 || z == -10) b[f + 8] = station % 8 == 0 ? POLISHED_BASALT : BROWN_TERRACOTTA;
                if (z >= -15 && z <= -13) b[f + 14] = station % 7 == 0 ? MUD_BRICKS : CYAN_TERRACOTTA;
                if (station % 13 < 2 && z >= -15 && z <= -9) {
                    b[f + 14] = EXPOSED_CUT_COPPER;
                    if (z == -9) Arrays.fill(b, f + 1, f + 15, POLISHED_BASALT);
                }
            }
            case 7 -> {
                if (z >= -13 && z <= -11 && station % 9 <= 5) {
                    b[f + 1] = POLISHED_BLACKSTONE;
                    b[f + 2] = z == -11 ? SMOOTH_STONE_SLAB : TINTED_GLASS;
                    if (z == -13 && station % 9 == 4) b[f + 3] = SEA_LANTERN;
                }
            }
            case 8 -> {
                if (radial >= 7 && radial <= 14) b[f + 1] = SNOW_BLOCK;
                if (radial <= 3) {
                    Arrays.fill(b, f + 1, f + 4, TUFF);
                    b[f + 4] = IRON_TRAPDOOR;
                }
            }
            default -> throw new IllegalArgumentException("Unknown service tier " + level);
        }
    }
}
