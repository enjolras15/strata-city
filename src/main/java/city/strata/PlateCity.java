package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;

/** Broad nested plates. District boundaries also drive the biome source, in block coordinates. */
final class PlateCity {
    static final int PERIOD = 1280;
    static final int LEVELS = 9;
    enum District { COAST, HOUSING, WORKS, SNOWFIELD }
    enum Plan { PLATES, CONTINENTAL, OLD_QUARTERS, STAGGERED }

    private PlateCity() {}

    static int local(int coordinate) {
        return Math.floorMod(coordinate + PERIOD / 2, PERIOD) - PERIOD / 2;
    }

    static int deck(int level) {
        return 112 + 160 * level;
    }

    static int radius(int level) {
        return 574 - 48 * level;
    }

    private static int distance(int dx, int dz) {
        int a = Math.abs(dx), b = Math.abs(dz);
        return Math.max(a, b) + Math.min(a, b) / 3;
    }

    static District district(int x, int y, int z) {
        if (y < 68) return District.COAST;
        int level = Math.max(0, Math.min(LEVELS - 1, Math.floorDiv(y - 68, 160)));
        int dx = local(x), dz = local(z);
        int d = distance(dx, dz);
        long sector = hash(727 + level, x - dx, z - dz);
        int industrial = (sector & 1) == 0 ? dx : -dx;
        int townEdge = 104 + (8 - level) * 12 + (int) (sector >>> 4 & 15);
        if (industrial > 27 && industrial > Math.abs(dz) / 2 && d < townEdge + 65) return District.WORKS;
        if (d < townEdge + (dz > 0 ? 18 : 0)) return District.HOUSING;
        return District.SNOWFIELD;
    }

    static void column(long seed, int x, int z, Material[] out) {
        column(seed, x, z, out, Plan.PLATES);
    }

    static void column(long seed, int x, int z, Material[] out, Plan plan) {
        boolean continental = plan != Plan.PLATES;
        int dx = local(x), dz = local(z);
        int d = distance(dx, dz);
        int coast = continental ? ContinentalCity.crossSection(seed, x, z)
            : d + (int) Math.round(terrainNoise(seed ^ 0x8badL, x, z, 70) * Math.min(14, Math.abs(dx) / 2));
        int well = continental ? ContinentalCity.wellDistance(seed, x, z, dx, dz) : Integer.MAX_VALUE;
        int last = LEVELS - 1;
        while (last >= 0 && margin(last, coast, well, continental) < 0) last--;
        boolean tower = Math.abs(dx) < 128 && Math.abs(dz) < 128;
        regionalSupports(seed, x, z, last, tower && !continental, out);
        if (last < 0 || !continental && dx * dx + dz * dz <= 17 * 17) return;

        long citySeed = hash(seed, x - dx, z - dz);
        long weathering = hash(seed, x >> 3, z >> 3);
        TowerNetwork network = plan == Plan.STAGGERED ? TowerNetwork.at(seed, x, z) : null;
        int towerTop = continental && tower ? ContinentalCity.towerTop(seed, x - dx, z - dz) : -1;
        TransferTower.Kind towerKind = plan == Plan.OLD_QUARTERS
            ? TransferTower.kind(seed, x - dx, z - dz) : TransferTower.Kind.LEGACY;
        for (int level = 0; level <= last; level++) {
            int top = deck(level);
            int margin = margin(level, coast, well, continental);
            int fracture = fracture(seed, dx, dz, level, margin, x, z);
            if (fracture < -2) continue;
            foundation(out, dx, dz, top, margin, fracture, weathering);
            if (fracture <= 1 || margin < 3) continue;

            if (network != null) {
                streetQuarter(out, network, seed, x, z, level, last, weathering);
                continue;
            }
            District district = district(x, top, z);
            if (plan == Plan.OLD_QUARTERS && level <= towerTop
                    && WashCourt.draw(out, citySeed, dx, dz, level, top)) continue;
            if (district == District.SNOWFIELD) {
                // Drift lines on exposed shelves. Snow from the weather uses vanilla skylight rules.
                if (level == last && Math.abs(dx) > 4 && (weathering & 15) < 11) set(out, top + 1, SNOW);
                if (Math.floorMod(dx, 83) == 19 && Math.floorMod(dz, 79) <= 2) {
                    fill(out, top + 1, top + 2, EXPOSED_CUT_COPPER);
                }
            } else if (d > 26 && !serviceYard(dx, dz, level)
                    && !(level <= towerTop && TransferTower.inYard(dx, dz, towerKind))) {
                if (district == District.HOUSING) housing(out, citySeed, dx, dz, level, top);
                else works(out, citySeed, dx, dz, level, top);
            }
        }
        if (dx >= -2 && dx <= 84 && dz >= -20 && dz <= 50) {
            City.regionalGalleries(seed, x, z, dx, dz, continental ? Math.min(last, towerTop) : last, out);
        }
        if (network != null) {
            network.draw(out, x, z);
        } else if (towerTop >= 0) {
            if (TransferTower.inYard(dx, dz, towerKind)) TransferTower.draw(out, dx, dz, towerTop, towerKind);
            if (towerKind == TransferTower.Kind.FREIGHT) TransferTower.freightLanding(out, dx, dz, towerTop);
        }
    }

    private static void streetQuarter(Material[] out, TowerNetwork network, long seed, int x, int z,
                                      int level, int last, long wear) {
        int top = deck(level);
        TowerNetwork.Tower hub = network.closest(level, x, z);
        if (hub == null) {
            if (level == last && (wear & 15) < 11) set(out, top + 1, SNOW);
            return;
        }
        int dx = x - hub.x(), dz = z - hub.z();
        if (hub.distance(x, z) <= 26 || TransferTower.inYard(dx, dz, hub.kind())
                || serviceYard(local(x), local(z), level)) return;
        long districtSeed = hash(seed, hub.x(), hub.z());
        if (WashCourt.draw(out, districtSeed, dx, dz, level, top)) return;
        switch (network.district(level, x, z)) {
            case HOUSING -> housing(out, districtSeed, dx, dz, level, top);
            case WORKS -> works(out, districtSeed, dx, dz, level, top);
            case SNOWFIELD -> {
                if (level == last && Math.abs(dx) > 4 && (wear & 15) < 11) set(out, top + 1, SNOW);
                if (Math.floorMod(dx, 83) == 19 && Math.floorMod(dz, 79) <= 2)
                    fill(out, top + 1, top + 2, EXPOSED_CUT_COPPER);
            }
            default -> throw new IllegalStateException("Unexpected coastal district on a plate");
        }
    }

    private static int margin(int level, int coast, int well, boolean continental) {
        return continental ? Math.min(ContinentalCity.halfWidth(level) - coast,
                well - ContinentalCity.wellRadius(level)) : radius(level) - coast;
    }

    private static boolean serviceYard(int dx, int dz, int level) {
        return dx >= 30 && dx <= 85 && Math.abs(dz) <= 21
            || level == 6 && dx >= 4 && dx <= 84 && dz >= 18 && dz <= 49;
    }

    // An elongated tear intersects some of each tier's outer edge. It opens into
    // the vault and the tier below. Keep the approaches to the tower continuous.
    private static int fracture(long seed, int dx, int dz, int level, int margin, int x, int z) {
        if (margin > 70 || Math.abs(dx) < 18 || Math.abs(dz) < 18) return 64;
        long side = hash(seed + level, x - dx, z - dz);
        int along = (side & 1) == 0 ? dx : dz;
        int cross = (side & 1) == 0 ? dz : dx;
        if ((side & 2) != 0) cross = -cross;
        if (cross < 0) return 64;
        int seam = (int) (side >>> 4 & 127) - 63 + cross / 3;
        return Math.abs(along - seam + (int) (terrainNoise(seed + level, x, z, 13) * 6))
                - (5 + (70 - margin) / 5);
    }

    private static void foundation(Material[] out, int x, int z, int top, int margin, int fracture, long wear) {
        int floor = top - 24;
        boolean edge = margin < 5 || fracture < 5;
        int rib = Math.min(Math.floorMod(x, 36), Math.floorMod(z, 48));
        fill(out, floor - (rib < 3 ? 7 : 3), floor - 1, DEEPSLATE_TILES);
        set(out, floor, POLISHED_ANDESITE);
        if (fracture < 0) return;
        if (rib == 0 && Math.abs(x) > 4 && Math.abs(z) > 4 && Math.floorMod(x + z, 12) < 3 && !edge) {
            fill(out, floor + 1, top - 3, TUFF);
        }
        if (Math.floorMod(x, 31) == 12) {
            set(out, top - 7, BROWN_TERRACOTTA);
            if (Math.floorMod(z, 8) == 0) fill(out, top - 6, top - 4, IRON_BARS);
        }
        if (edge && Math.floorMod(x + z, 29) < 3) fill(out, floor + 1, top - 3, GRAY_CONCRETE);
        fill(out, top - (rib < 4 ? 5 : 3), top - 1, GRAY_CONCRETE);
        boolean joint = Math.floorMod(x, 16) == 0 || Math.floorMod(z, 20) == 0;
        set(out, top, edge ? CRACKED_STONE_BRICKS : joint ? POLISHED_ANDESITE : (wear & 7) == 0 ? TUFF : LIGHT_GRAY_CONCRETE);
    }

    private static void housing(Material[] out, long seed, int dx, int dz, int level, int top) {
        // Mirrored lots face the main avenue on either side. A door, a stairwell,
        // a bedstead and a sink make a dwelling legible even with a missing facade.
        int across = Math.abs(dx);
        if (across < 3 || Math.abs(dz) < 5) return;
        boolean dense = distance(dx, dz) < 86 + (8 - level) * 8;
        if (across < 6) {
            if (dense) {
                // A shared concrete arcade joins the front doors along the avenue.
                set(out, top, POLISHED_ANDESITE);
                set(out, top + 5, GRAY_CONCRETE);
                if (across == 3 && Math.floorMod(dz, 14) == 0) fill(out, top + 1, top + 4, STONE_BRICKS);
            }
            return;
        }
        int lotX = Math.floorDiv(across - 6, 23), lotZ = Math.floorDiv(dz, 29);
        int u = Math.floorMod(across - 6, 23), v = Math.floorMod(dz, 29);
        long lot = hash(seed + level * 31L, dx < 0 ? ~lotX : lotX, lotZ);
        int width = 12 + (int) (lot & 3), depth = 17 + (int) (lot >>> 3 & 7);
        if (!dense && (lot >>> 7 & 3) == 0 || u > width || v < 2 || v > depth) return;
        int floors = (dense ? 3 : 1) + (int) (lot >>> 9 & 3);
        int height = floors * 5;
        boolean shell = u == 0 || u == width || v == 2 || v == depth;
        boolean lostCorner = (lot & 64) != 0 && u >= width - 3 && v > depth - 4;
        int door = 6 + (int) (lot >>> 14 & 3);
        for (int storey = 0; storey < floors; storey++) {
            int y = top + storey * 5;
            if (lostCorner && storey >= floors / 2) break;
            if (shell) {
                fill(out, y + 1, y + 4, (lot & 32) == 0 ? TUFF : WHITE_TERRACOTTA);
                boolean window = u == 0 || u == width ? v % 6 >= 2 && v % 6 <= 4 : u % 5 == 2;
                if (window) fill(out, y + 2, y + 3, (lot & 128) == 0 ? TINTED_GLASS : AIR);
                if (u == 0 && v >= door && v <= door + 1 && storey == 0) fill(out, y + 1, y + 3, AIR);
            } else if (u == width - 1 && v == 5) {
                fill(out, y + 1, y + 5, LADDER_SOUTH);
            } else if (u == width - 1 && v == 4) {
                fill(out, y + 1, y + 5, STONE_BRICKS);
            } else if (u >= 2 && u <= 3 && v == depth - 1) {
                set(out, y + 1, u == 2 ? SPRUCE_PLANKS : WHITE_TERRACOTTA);
            } else if (u == 1 && v == 3) {
                set(out, y + 1, CAULDRON);
            } else if (u == width / 2 && v > depth / 2 && v < depth - 2) {
                fill(out, y + 1, y + 4, LIGHT_GRAY_CONCRETE);
            }
            if (u != width - 1 || v != 5) set(out, y + 5, shell ? POLISHED_ANDESITE : SPRUCE_PLANKS);
        }
        if (!lostCorner && (u == 0 || v == 2) && v % 9 != 0) set(out, top + height + 1, STONE_BRICKS);
    }

    private static void works(Material[] out, long seed, int x, int z, int level, int top) {
        if (Math.abs(x) < 5 || Math.abs(z) < 5) return;
        int u = Math.floorMod(x, 48) - 24, v = Math.floorMod(z, 48) - 24;
        long bay = hash(seed + level * 19L, Math.floorDiv(x, 48), Math.floorDiv(z, 48));
        int r2 = u * u + v * v;
        int radius = 9 + (int) (bay & 3), height = 14 + (int) (bay >>> 4 & 15);
        if (r2 <= radius * radius) {
            if (r2 > (radius - 2) * (radius - 2)) {
                fill(out, top + 1, top + height, WEATHERED_COPPER);
                for (int y = 4; y < height; y += 7) set(out, top + y, EXPOSED_CUT_COPPER);
                if (u < 0 && Math.abs(v) <= 1) fill(out, top + 1, top + 3, AIR);
            }
            if (v < radius - 2 || (bay & 128) == 0) set(out, top + height, GRAY_CONCRETE);
        } else if (v == 0 || v == 1) {
            fill(out, top + 6, top + 7, BROWN_TERRACOTTA);
            if (Math.floorMod(u, 11) == 0) fill(out, top + 1, top + 5, POLISHED_BASALT);
        }
    }
}
