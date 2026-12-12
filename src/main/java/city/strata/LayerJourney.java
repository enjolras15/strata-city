package city.strata;

import static city.strata.City.*;
import static city.strata.Material.*;
import static city.strata.PlateCity.deck;
import static city.strata.PlateCity.local;

/** Each district grows from the joint between two tower approaches. A traveller ascending
 * and one descending see the same public entrance on opposite sides of their journey. */
final class LayerJourney {
    record Site(int x, int z) {}
    private static final ThreadLocal<LayerJourney> LAST = new ThreadLocal<>();
    private final long seed;
    private final int cx, cz;
    private final Site[] sites = new Site[9];
    private final TowerNetwork towers;

    private LayerJourney(long seed, int cx, int cz) {
        this.seed = seed;
        this.cx = cx;
        this.cz = cz;
        towers = TowerNetwork.at(seed, cx, cz);
        for (int i = 0; i < 7; i++) {
            var street = towers.street(i);
            if (street == null) continue;
            int a = towers.arrival(i).x(), b = towers.departure(i).x();
            // Always between footings, never in a spiral yard or one of the longitudinal streets.
            int bays = Math.abs(a - b) / TowerNetwork.PITCH;
            int bay = Math.floorMod(hash(seed + 19 * i, cx, cz), bays);
            sites[i] = new Site(Math.min(a, b) + 128 + bay * TowerNetwork.PITCH, street.bendZ);
        }
        if (towers.arrival(7) != null) sites[7] = new Site(cx, cz + Snowmelt.CROSSING);
        var last = towers.arrival(8);
        if (last != null) {
            int step = last.x() > cx ? -1 : 1;
            sites[8] = new Site(last.x() + step * 128, Math.min(cz + 128, last.z() + 128));
        }
    }

    private static LayerJourney at(long seed, int x, int z) {
        int cx = x - local(x), cz = z - local(z);
        LayerJourney cached = LAST.get();
        if (cached == null || cached.seed != seed || cached.cx != cx || cached.cz != cz) {
            cached = new LayerJourney(seed, cx, cz);
            LAST.set(cached);
        }
        return cached;
    }

    static Site district(long seed, int x, int z, int index) {
        return at(seed, x, z).sites[index];
    }

    static void column(long seed, int x, int z, Material[] out) {
        DistantJourney.draw(seed, x, z, out, false);
        LayerJourney area = at(seed, x, z);
        if (Math.abs(z - area.cz) > 545 || Math.abs(x - area.cx) > 555) return;
        ServiceBays.draw(out, seed, x, z, area.cx, area.cz);
        for (int i = 0; i < 7; i++) {
            Site gate = area.sites[i];
            if (gate == null) continue;
            int u = x - gate.x, v = gate.z - z, top = deck(i);
            int a = Math.abs(u);
            boolean train = i == 2 && (area.cx != 0 || area.cz != 0);
            if (v >= 6 && v <= 76 && a <= (train ? 120 : 88)) {
                long localSeed = hash(seed + i, gate.x, gate.z);
                fill(out, top - 3, top, POLISHED_ANDESITE);
                fill(out, top + 1, top + 112, AIR);
                area.place(out, localSeed, i + 1, u, v, top);
            } else if (v >= -12 && v <= 5 && a <= 88) {
                // The old transit marks stay in the ground. Never seal the entrance with
                // the last wall of a housing lot or a tall support cut short at the road.
                fill(out, top + 1, top + 25, AIR);
                if (v == 0) {
                    if (a == 0) set(out, top, area.towers.arrival(i).x() < gate.x ? WAY_EAST : WAY_WEST);
                } else if (Math.abs(v) >= 2) {
                    set(out, top, a <= 5 && v > 0 ? EXPOSED_CUT_COPPER : POLISHED_ANDESITE);
                }
                if (a <= 24) layerGate(out, i + 1, u, v, top);
            } else {
                area.corridor(out, i, x, z, top);
            }
        }
        if (area.sites[8] != null) area.summit(out, x, z);
        if (area.cx == 0 && area.cz == 0 && x == 0 && z == Snowmelt.CROSSING)
            set(out, deck(7), WAY_NORTH);
    }

    private void place(Material[] out, long sector, int level, int u, int v, int top) {
        // Only the home district has this full set. Outlying streets may have a ruin,
        // a different use for the same bay, or a long empty view under the plate.
        boolean home = cx == 0 && cz == 0;
        if (!home && (sector & 3) == 0) {
            freightYard(out, u, v, top, sector);
            return;
        }
        if (!home && (level == 4 || level == 7) && (sector & 1) != 0) {
            LampTemple.draw(out, sector, u, v, top);
            return;
        }
        switch (level) {
            case 1, 2 -> WaterDepths.draw(out, sector, level, u, v, top);
            case 3 -> {
                if (home) RailHall.draw(out, sector, u, v, top);
                else if (v <= 64) StillTrain.draw(out, sector, u, v, top);
            }
            case 4, 7 -> QuietCourts.draw(out, sector, level, u, v, top);
            case 5, 6 -> IndustrialCrossing.draw(out, sector, level, u, v, top);
            default -> throw new IllegalArgumentException("No room at level " + level);
        }
    }

    private static void freightYard(Material[] out, int x, int v, int y, long key) {
        int a = Math.abs(x);
        if (v >= 12 && v <= 71 && a >= 15 && a < 82) {
            int row = (a - 15) / 12;
            if (v < 55 && a % 12 < 4 && (hash(key, row, v / 9) & 7) != 0) {
                int height = 2 + (int) (hash(key, row, v / 9) & 7);
                fill(out, y + 1, y + height, row % 2 == 0 ? TUFF : MUD_BRICKS);
            }
            if (v % 16 <= 2 && a >= 66 && a <= 69) {
                fill(out, y + 1, y + 46, POLISHED_BASALT);
                fill(out, y + 35, y + 37, WEATHERED_COPPER);
            }
        }
        if (a <= 69 && v % 16 <= 2 && v >= 16 && v <= 66) {
            fill(out, y + 42, y + 46, POLISHED_BASALT);
            if (x % 9 == 0) fill(out, y + 39, y + 41, IRON_BARS);
        }
    }

    private static final int[] DIGITS = {0, 0b010110010010111, 0b111001111100111,
            0b111001111001111, 0b101101111001001, 0b111100111001111,
            0b111100111101111, 0b111001010010010, 0b111101111101111, 0b111101111001111};

    // A brass numeral on the wall across the street. Both roads can see the projecting lamps.
    private static void layerGate(Material[] out, int floor, int u, int v, int y) {
        int a = Math.abs(u);
        if (v >= -11 && v <= -9 && a <= 9) {
            fill(out, y + 1, y + 20, POLISHED_BASALT);
            fill(out, y + 19, y + 20, WEATHERED_COPPER);
            if (v == -9 && a <= 4) {
                for (int h = 0; h < 15; h++) {
                    int pixel = h / 3 * 3 + (4 + u) / 3;
                    if ((DIGITS[floor] & (1 << pixel)) != 0) set(out, y + 3 + h, OCHRE_FROGLIGHT);
                }
            }
        }
        if (a == 8 && v == 5) {
            fill(out, y + 1, y + 12, POLISHED_BASALT);
            fill(out, y + 8, y + 11, floor <= 2 ? SEA_LANTERN : OCHRE_FROGLIGHT);
            set(out, y + 13, WEATHERED_COPPER);
        }
    }

    private void corridor(Material[] out, int i, int x, int z, int y) {
        var a = towers.arrival(i);
        var b = towers.departure(i);
        int bend = sites[i].z;
        int u, along;
        boolean transverse = Math.abs(z - bend) <= 18;
        if (transverse && x >= Math.min(a.x(), b.x()) && x <= Math.max(a.x(), b.x())) {
            u = z - bend;
            along = x;
            if (Math.min(Math.abs(x - a.x()), Math.abs(x - b.x())) <= 19) return;
        } else {
            transverse = false;
            var end = Math.abs(x - a.x()) <= 18 ? a : b;
            u = x - end.x();
            if (Math.abs(u) > 18 || z < Math.min(end.z(), bend) || z > Math.max(end.z(), bend)
                    || Math.abs(z - end.z()) <= 42 || Math.abs(z - bend) <= 19) return;
            along = z;
        }
        if (Math.abs(u) <= 4 || Math.abs(x - cx) <= 148 && z - cz >= 145) return;
        // These repeat along the actual street, changing the skyline and the light on the drive.
        int d = Math.abs(u), rib = Math.floorMod(along, 24);
        if (i == 0 && d <= 10) {
            fill(out, y + 1, y + 7, AIR);
            set(out, y, d == 5 || d == 10 ? STONE_BRICKS : WATER);
            set(out, y - 1, rib == 2 && d == 7 ? SEA_LANTERN : DEEPSLATE_TILES);
        } else if ((i == 1 || i == 4) && d <= 11) {
            int h = y + (i == 1 ? 18 : 8);
            if (rib <= 1 && d == 10) fill(out, y + 1, h, POLISHED_BASALT);
            if (d <= 10 && rib <= 1) set(out, h, POLISHED_BASALT);
            if (d >= 6 && d <= 10)
                fill(out, h + 1, h + (d == 8 ? 1 : 4), rib == 6 ? POLISHED_BLACKSTONE :
                        i == 1 ? EXPOSED_CUT_COPPER : WEATHERED_COPPER);
        } else if (i == 2 && d <= 8) {
            if (d == 7) {
                set(out, y, SPRUCE_PLANKS);
                set(out, y + 1, transverse ? RAIL_EAST : RAIL);
            } else set(out, y, GRAVEL);
            set(out, y - 1, STONE_BRICKS);
        } else if (i == 3 && d <= 10) {
            if (d == 9 && rib % 8 == 0) fill(out, y + 1, y + 6, BROWN_TERRACOTTA);
            fill(out, y + 6, y + 7, SPRUCE_PLANKS);
            if (d == 5 && rib % 8 == 0) set(out, y + 5, OCHRE_FROGLIGHT);
        } else if (i == 5 && d <= 11 && rib <= 4) {
            if (d >= 9) fill(out, y + 1, y + 70, DEEPSLATE_TILES);
            fill(out, y + (d - 4) * 4, y + (d - 4) * 4 + 5, CYAN_TERRACOTTA);
        } else if (i == 6 && d >= 7 && d <= 9 && rib < 16) {
            fill(out, y + 1, y + 4, GRAY_CONCRETE);
            if (d == 7 && rib % 2 == 0) set(out, y + 2, WEATHERED_COPPER);
        }
    }

    private void summit(Material[] out, int x, int z) {
        var arrival = towers.arrival(8);
        Site site = sites[8];
        int top = deck(8), u = x - site.x, v = site.z - z;
        int step = Integer.signum(site.x - arrival.x());
        int along = (x - arrival.x()) * step;
        if (Math.abs(x - arrival.x()) <= 5 && z >= Math.min(arrival.z(), site.z)
                && z <= Math.max(arrival.z(), site.z) && Math.abs(z - arrival.z()) >= 16) {
            fill(out, top - 2, top, POLISHED_ANDESITE);
            fill(out, top + 1, top + 12, AIR);
            if (x == arrival.x() && (z == site.z || Math.abs(z - arrival.z()) % 32 == 16))
                set(out, top, z == site.z ? step > 0 ? WAY_EAST : WAY_WEST :
                        site.z > arrival.z() ? WAY_SOUTH : WAY_NORTH);
        }
        if (Math.abs(u) <= 104 && v >= 6 && v <= 68) {
            fill(out, top - 2, top, POLISHED_ANDESITE);
            fill(out, top + 1, top + 116, AIR);
            long key = hash(seed + 9, cx, cz);
            if ((cx != 0 || cz != 0) && (key & 1) != 0) {
                Horizon.draw(out, key, u, v, top);
                for (int h = 1; h <= 9; h++) {
                    if (out[top + 64 + h] == STONE_BRICK_STAIRS_SOUTH)
                        set(out, top + h, STONE_BRICK_STAIRS_NORTH);
                }
            } else {
                SnowLibrary.draw(out, key, u, v, top);
                if (out[top + 65] == LADDER_SOUTH) {
                    for (int h = 1; h <= 66 && out[top + 64 + h] == LADDER_SOUTH; h++)
                        set(out, top + h, LADDER_NORTH);
                }
            }
        }
        boolean home = cx == 0 && cz == 0;
        if (along > 0 && along <= (home ? Math.abs(arrival.x()) + 6 : 221) && v >= -12 && v <= 5) {
            fill(out, top - 3, top, POLISHED_ANDESITE);
            fill(out, top + 1, top + 35, AIR);
            if (v == 0 && (along == 128 || along % 24 == 8))
                set(out, top, step > 0 ? WAY_EAST : WAY_WEST);
            if (Math.abs(v) == 4 && along % 16 == 0) set(out, top, SEA_LANTERN);
            if (Math.abs(v) > 4 && (hash(seed, x >> 2, z >> 2) & 7) < 6) set(out, top + 1, SNOW);
            if (Math.abs(u) <= 24 && v < 6) layerGate(out, 9, u, v, top);
        }
        if (home && Math.abs(x) <= 54 && z >= site.z && z <= 211)
            overlook(out, x, z, site.z, top);
    }

    // After the books, the street empties out above the light well of the waterworks.
    // The last span is narrower than the road. Its slotted sides let the traveller
    // look back down toward the roof of the eighth street, 160 blocks below.
    private void overlook(Material[] out, int x, int z, int start, int top) {
        int a = Math.abs(x);
        long patch = hash(seed, x >> 2, z >> 2);
        if (z < 141 && z - start > 14 && a > 5) {
            if (out[top + 64] == AIR) return;
            if (a < 29) fill(out, top + 1, top + 106, AIR);
            if (out[top + 65] != AIR) return;
            int drift = Math.max(0, (int) (terrainNoise(seed, x, z, 19) * 4));
            if (a > 11) fill(out, top + 1, top + drift, SNOW_BLOCK);
            if ((patch & 7) != 0) set(out, top + (a > 11 ? drift : 0) + 1, SNOW);
            return;
        }
        int width = z < 141 ? 5 : z < 184 ? 4 : 11 - Math.max(0, z - 204);
        if (a > width) return;
        fill(out, top + 1, top + 106, AIR);
        fill(out, top - 3, top, a == width ? POLISHED_BASALT : POLISHED_ANDESITE);
        if (z < 141) {
            if (a == 0 && z == start) set(out, top, WAY_SOUTH);
            if (a == 4 && z - start >= 16 && z % 32 == 0) {
                fill(out, top + 1, top + 3, WEATHERED_COPPER);
                set(out, top + 4, SEA_LANTERN);
            } else if (a >= 2 && (patch & 7) != 0) set(out, top + 1, SNOW);
            return;
        }
        if (a == width || z == 211 || z == 184 && a >= 5) set(out, top + 1, IRON_BARS);
        if (z >= 148 && z < 184 && a == 2) fill(out, top - 3, top, GLASS);
        if (z >= 184 && a < width && (patch & 7) != 0) set(out, top + 1, SNOW);
        if (z >= 193 && z <= 196 && x >= 4 && x <= 7)
            fill(out, top + 1, top + 4, POLISHED_BLACKSTONE);
        if (z == 190 && (x == -4 || x == -2)) set(out, top + 1, REST_SEAT);
        if (z <= 178 && a == 3) fill(out, top - 4 - (178 - z) / 2, top - 4, DEEPSLATE_TILES);
    }
}
