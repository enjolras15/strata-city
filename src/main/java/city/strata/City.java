package city.strata;

import java.util.Arrays;
import static city.strata.Material.*;

/** An eroded artificial continent; every sample is independent of chunk order. */
public final class City {
    private static final int MIN_Y = -64;
    private static final int SEA = 2;
    private static final int[] DECKS = {112, 272, 432, 592, 752, 912, 1072, 1232, 1392};
    private static final int SHAFT_FLOOR_DEPTH = 24;
    private static final ThreadLocal<District> LAST_DISTRICT = new ThreadLocal<>();

    private City() {}

    /** Samples a world column into a 1600-element, air-filled array starting at Y=-64. */
    public static void column(long seed, int x, int z, Material[] out) {
        column(seed, x, z, out, false, false, false);
    }

    /** Trial variant for the new world preset; other generators retain the release layout. */
    public static void column(long seed, int x, int z, Material[] out, boolean walls, boolean broken) {
        column(seed, x, z, out, true, walls, broken);
    }

    private static void column(long seed, int x, int z, Material[] out,
                               boolean trial, boolean walls, boolean broken) {
        int dx = (x + 128 & 255) - 128, dz = (z + 128 & 255) - 128;
        int cx = x - dx, cz = z - dz;
        District district = district(seed, cx, cz);
        int ground = ground(seed, x, z, dx, dz, out);
        // Aprons have level exits. Outside them the upper and lower skins bend independently.
        double apron = clamp((Math.max(Math.abs(dx), Math.abs(dz)) - 27) / 32.0);
        int coreDistance = dx * dx + dz * dz;
        for (int i = 0; i < DECKS.length; i++) {
            Shelf shelf = district.shelves[i];
            double weather = terrainNoise(shelf.seed, x, z, 32);
            int margin = shelf.margin(dx, dz, weather);
            if (margin < 0) continue;
            int top = shelf.surface(x, z, apron);
            int depth = district.depth(i, dx, dz, margin, apron, weather);
            boolean exposed = shelf.exposed(dx, dz);
            if (exposed && margin < shelf.setback) {
                exposedEdge(out, x, z, top, depth, margin, shelf);
            } else {
                foundation(out, x, z, dx, dz, top, depth, margin, weather, shelf);
                if (i > 0 && margin >= shelf.setback) {
                    if (exposed && margin <= shelf.setback + 1) {
                        recessedWall(out, x, z, top - depth, top, shelf);
                    } else {
                        maintenanceRoom(out, dx, dz, top - depth, shelf);
                    }
                }
            }
            if (coreDistance >= 24 * 24) Skyline.decorate(seed, x, z, i + 1, top, out);
            if (i + 1 < DECKS.length) {
                district.frames[i].draw(out, x, z, dx, dz, top, i, district, apron);
            }
        }
        for (Pier pier : district.piers) pier.draw(out, dx, dz, ground);
        serviceGalleries(out, dx, dz, district, DECKS.length - 1);
        shaft(out, dx, dz, ground);
        if (trial && cx == 0 && cz == 0) district.court.draw(out, dx, dz, walls, broken);
    }

    // The elbow of the central service gallery connects the south door to the eastern works.
    private static void serviceGalleries(Material[] out, int dx, int dz, District district, int lastDeck) {
        boolean corridor = dx >= -2 && dx <= 29 && Math.abs(dz - 20) <= 2
                || Math.abs(dx - 27) <= 2 && dz >= -2 && dz <= 22
                || dx >= 25 && dx <= 30 && Math.abs(dz) <= 2;
        if (corridor) {
            for (int i = 0; i <= lastDeck; i++) {
                int floor = DECKS[i] - SHAFT_FLOOR_DEPTH;
                fill(out, floor - 1, floor, POLISHED_ANDESITE);
                fill(out, floor + 1, floor + 4, AIR);
            }
        }
        if (dx >= 30 && dx <= 84 && Math.abs(dz) <= 20) {
            for (int i = 0; i <= lastDeck; i++) {
                ServiceQuarter.draw(district.worksSeed, dx, dz, i, DECKS[i], out);
            }
        }
    }

    static void regionalGalleries(long seed, int x, int z, int dx, int dz, int lastDeck, Material[] out) {
        District district = district(seed, x - dx, z - dz);
        serviceGalleries(out, dx, dz, district, lastDeck);
        if (lastDeck < 6 || district.court == null) return;
        int floor = DECKS[6] - SHAFT_FLOOR_DEPTH;
        if (dx >= -2 && dx <= 82 && Math.abs(dz - 20) <= 2) {
            fill(out, floor - 1, floor, POLISHED_ANDESITE);
            fill(out, floor + 1, floor + 4, AIR);
        }
        district.court.draw(out, dx, dz, false, true);
    }

    static DrawerCourt wallSite(long seed, int cx, int cz) {
        DrawerCourt court = district(seed, cx, cz).court;
        return court != null && court.hasWallSite() ? court : null;
    }

    private static double clamp(double x) {
        return Math.max(0, Math.min(x, 1));
    }

    private static void recessedWall(Material[] out, int x, int z, int floor, int top, Shelf shelf) {
        int panel = Math.floorMod(x + z + shelf.stain, 26);
        if (panel < 6) return;
        fill(out, floor + 1, top - 4, GRAY_CONCRETE);
        if (panel >= 9 && panel <= 19) fill(out, floor + 3, floor + 7, AIR);
    }

    /** A four-block leading edge above a recessed maintenance gallery, exposed in the torn flank. */
    private static void exposedEdge(Material[] out, int x, int z, int top, int depth, int margin, Shelf shelf) {
        int floor = top - depth;
        int bay = Math.floorMod(x - z + shelf.stain, 31);
        set(out, top, bay < 3 ? CRACKED_STONE_BRICKS : LIGHT_GRAY_CONCRETE);
        fill(out, top - 2, top - 1, GRAY_CONCRETE);
        set(out, top - 3, TUFF);
        if (margin <= 2 && bay >= 27) {
            set(out, top, AIR);
            set(out, top - 1, CRACKED_STONE_BRICKS);
            if (bay == 29) fill(out, top - 9, top - 4, CHAIN);
        }
        // The narrow gallery meets a door in the inner retaining wall. Its floor and the
        // upper lip end at different offsets, exposing the void beneath the projecting slab.
        int front = shelf.setback - 5;
        if (margin >= front) {
            fill(out, floor - 1, floor, POLISHED_ANDESITE);
            if (margin == front && bay < 23) set(out, floor + 1, IRON_BARS);
            if (margin == front + 2 && bay == 0) fill(out, floor + 4, top - 4, CHAIN);
            if (margin >= front + 2) {
                // A second, elevated service run ramps down to the lower walkway every 48 blocks.
                int station = Math.floorMod((shelf.face & 1) == 0 ? z + shelf.stain : x + shelf.stain, 48);
                int rise = Math.min(16, Math.min(station, 48 - station));
                set(out, floor + rise, STONE_BRICKS);
            }
            if (margin >= shelf.setback - 2 && bay <= 2) {
                fill(out, floor - 4, floor - 2, STONE_BRICKS);
                fill(out, floor + 5, top - 4, POLISHED_ANDESITE);
            }
        }
    }

    /** Small maintenance rooms within the foundation, furnished along the back wall. */
    private static void maintenanceRoom(Material[] out, int dx, int dz, int floor, Shelf shelf) {
        if (Math.abs(dx) < 30 || Math.abs(dz) < 20) return;
        int u = Math.floorMod(dx + shelf.stain, 53) - 27;
        int v = Math.floorMod(dz - shelf.stain, 49) - 24;
        if (u < 0 || u > 10 || v < 0 || v > 9) return;
        // Leave a low, dark shell under the much taller service vault.
        fill(out, floor + 1, floor + 5, AIR);
        set(out, floor + 6, DEEPSLATE_TILES);
        boolean doorway = v == 0 && u >= 4 && u <= 6;
        if (u == 0 || u == 10 || v == 0 || v == 9) {
            fill(out, doorway ? floor + 4 : floor + 1, floor + 5, TUFF);
            if (u == 10 && v >= 4 && v <= 6) set(out, floor + 3, IRON_BARS);
            if (v == 0 && u == 7 && (Math.floorDiv(dx + shelf.stain, 53) & 3) == 0) {
                set(out, floor + 4, SEA_LANTERN);
            }
        } else if (v >= 7 && u >= 1 && u <= 4) {
            set(out, floor + 1, SPRUCE_PLANKS);
            if (u == 1) set(out, floor + 2, LIGHT_GRAY_CONCRETE);
        } else if (u == 9 && v >= 2 && v <= 5) {
            set(out, floor + 1, POLISHED_ANDESITE);
            set(out, floor + 2, EXPOSED_CUT_COPPER);
        }
    }

    private static int ground(long seed, int x, int z, int dx, int dz, Material[] out) {
        double relief = terrainNoise(seed, x, z, 128) * 27
                + terrainNoise(seed ^ 0x345826dL, x, z, 32) * 4;
        // Each service tower stands on a dry apron with a continuous graded approach.
        double apron = Math.min(1, Math.max(0, (Math.max(Math.abs(dx), Math.abs(dz)) - 28) / 28.0));
        int top = (int) Math.round(8 + (relief - 6) * apron);
        set(out, -64, BEDROCK);
        fill(out, -63, Math.min(top - 3, -30), DEEPSLATE);
        fill(out, -29, top - 3, STONE);
        long detail = hash(seed, x, z);
        if ((detail & 3) == 0) {
            int oreY = -56 + (int) (detail >>> 22 & 31);
            if (oreY < top - 3) set(out, oreY, (detail & 8) == 0 ? IRON_ORE : COPPER_ORE);
        }
        if ((detail & 7) == 1 && top > -18) set(out, -18 + (int) (detail >>> 16 & 7), COAL_ORE);
        Material surface = top <= SEA + 2 ? SAND : GRAVEL;
        if (Math.abs(dx) < 15 && Math.abs(dz) < 16) surface = (x & 7) == 0 ? POLISHED_ANDESITE : SMOOTH_STONE;
        fill(out, top - 2, top - 1, TUFF);
        set(out, top, surface);
        fill(out, top + 1, SEA, WATER);
        return top;
    }

    static void fill(Material[] out, int from, int to, Material material) {
        if (to >= from) Arrays.fill(out, from - MIN_Y, to - MIN_Y + 1, material);
    }

    static void set(Material[] out, int y, Material material) {
        out[y - MIN_Y] = material;
    }

    static double terrainNoise(long seed, int x, int z, int scale) {
        int gx = Math.floorDiv(x, scale);
        int gz = Math.floorDiv(z, scale);
        double tx = Math.floorMod(x, scale) / (double) scale;
        double tz = Math.floorMod(z, scale) / (double) scale;
        tx *= tx * (3 - 2 * tx);
        tz *= tz * (3 - 2 * tz);
        double low = lerp(sample(seed, gx, gz), sample(seed, gx + 1, gz), tx);
        double high = lerp(sample(seed, gx, gz + 1), sample(seed, gx + 1, gz + 1), tx);
        return lerp(low, high, tz);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static double sample(long seed, int x, int z) {
        return (hash(seed, x, z) >>> 11) * 0x1.0p-52 - 1;
    }

    static long hash(long seed, int x, int z) {
        long bits = seed ^ x * 0x632be59bd9b4e019L ^ z * 0x9e3779b97f4a7c15L;
        bits = (bits ^ bits >>> 30) * 0xbf58476d1ce4e5b9L;
        bits = (bits ^ bits >>> 27) * 0x94d049bb133111ebL;
        return bits ^ bits >>> 31;
    }



    private static void foundation(Material[] out, int x, int z, int dx, int dz,
                                   int top, int depth, int margin, double weather, Shelf shelf) {
        int floor = top - depth;
        int cut = Math.max(0, 8 - margin);
        int rubble = ((x >> 2) * 17 + (z >> 2) * 31 + shelf.stain) & 7;
        boolean edge = margin <= 8;
        // Deep longitudinal ribs and stepped, torn bedding are visible from the ground.
        int underside = floor - 3 - (int) ((1 + weather) * 2);
        int seam = Math.floorMod(x + (z >> 1) + shelf.stain, 49);
        if (seam < 6 && margin > 3) underside -= 3 + Math.min(seam, 5 - seam);
        if (edge) underside += cut / 2;
        fill(out, underside, floor - 2, DEEPSLATE_TILES);
        fill(out, Math.max(underside, floor - 2), floor - 1, rubble == 0 ? TUFF : GRAY_CONCRETE);
        set(out, floor, edge ? CRACKED_STONE_BRICKS : STONE_BRICKS);

        // At fractured edges portions of both skins project past the surviving wall.
        // The openings reveal several storeys of gallery, ribs and service conduits.
        int segment = Math.floorMod(x + 2 * z + shelf.stain, 43);
        int ceiling = top - 5 - (int) ((weather + 1) * 1.5);
        if (edge && segment >= 9 && segment <= 31) {
            fill(out, floor + 1, floor + 2 + rubble / 2, TUFF);
            if (rubble < 4) fill(out, ceiling - 3, ceiling - 1, BROWN_TERRACOTTA);
        } else if (edge) {
            fill(out, floor + 1, ceiling - 1, GRAY_CONCRETE);
            fill(out, floor + depth / 3, floor + depth / 3 + 1, MUD_BRICKS);
            if (segment <= 2) fill(out, floor + 3, ceiling, POLISHED_ANDESITE);
        } else {
            int bx = Math.floorMod(x + shelf.stain, 53) - 26;
            int bz = Math.floorMod(z + (x >> 2) + shelf.stain / 3, 41) - 20;
            boolean aisle = Math.abs(dx) <= 4 || Math.abs(dz) <= 4;
            if (!aisle && Math.abs(bx) <= 4 && Math.abs(bz) <= 7) {
                // Nearer the crown, the upright broadens into the roof's arch.
                int h = Math.abs(bx) < 3 && Math.abs(bz) < 3 ? floor + 1
                        : ceiling - (8 - Math.abs(bx)) * (9 - Math.abs(bz)) / 7;
                fill(out, Math.max(floor + 1, h), ceiling - 1, POLISHED_ANDESITE);
            }
            if (!aisle && bz <= -15 && bx >= 9 && bx <= 14) {
                fill(out, floor + 1, floor + 5, MUD_BRICKS);
                set(out, floor + 6, BROWN_TERRACOTTA);
            }
            if (bz == 11 || bz == 12) {
                set(out, ceiling - 3, rubble == 1 ? EXPOSED_CUT_COPPER : BROWN_TERRACOTTA);
                if ((x & 15) == 0) fill(out, ceiling - 2, ceiling - 1, IRON_BARS);
            }
            if ((x & 15) == 0 && (z & 15) == 0) set(out, floor, SEA_LANTERN);
        }
        fill(out, ceiling, top - 3, GRAY_CONCRETE);
        set(out, top - 2, edge ? BROWN_TERRACOTTA : TUFF);
        set(out, top - 1, edge && rubble < 3 ? STONE_BRICKS : LIGHT_GRAY_CONCRETE);
        // Long casting seams and subtle changes of aggregate read at walking scale.
        boolean joint = Math.floorMod(x + (z >> 3) + shelf.stain, 28) == 0 || (z & 31) == 0;
        Material skin = joint ? POLISHED_ANDESITE : weather > 0.3 ? TUFF : LIGHT_GRAY_CONCRETE;
        if (edge && rubble < 4) skin = CRACKED_STONE_BRICKS;
        set(out, top, skin);
    }

    private static District district(long seed, int cx, int cz) {
        District result = LAST_DISTRICT.get();
        if (result == null || result.seed != seed || result.x != cx || result.z != cz) {
            result = new District(seed, cx, cz);
            LAST_DISTRICT.set(result);
        }
        return result;
    }

    /** The original shoreline and footings carry the larger plates as well. */
    static void regionalSupports(long seed, int x, int z, int lastDeck, boolean transferTower, Material[] out) {
        int dx = (x + 128 & 255) - 128, dz = (z + 128 & 255) - 128;
        int ground = ground(seed, x, z, dx, dz, out);
        District district = district(seed, x - dx, z - dz);
        for (Pier pier : district.piers) {
            if (pier.baseDeck < 0) pier.draw(out, dx, dz, ground, lastDeck);
        }
        if (dx * dx + dz * dz > 32 * 32) return;
        shaft(out, dx, dz, ground);
        if (!transferTower) {
            // Small service shafts stay with their old foundations. Only a regional
            // transfer tower serves all nine plates. Isolated coastal stumps are capped.
            int cap = lastDeck < 0 ? 48 : DECKS[0] + 2;
            Arrays.fill(out, cap + 1 - MIN_Y, out.length, AIR);
            if (dx * dx + dz * dz < 15 * 15 && (dx != 0 || dz != 0)) set(out, cap, GRAY_CONCRETE);
        }
    }

    private static final class District {
        final long seed;
        final int x, z;
        final Shelf[] shelves = new Shelf[DECKS.length];
        final Pier[] piers = new Pier[4];
        final GalleryFrame[] frames = new GalleryFrame[DECKS.length - 1];
        final long worksSeed;
        final DrawerCourt court;

        District(long seed, int x, int z) {
            this.seed = seed;
            this.x = x;
            this.z = z;
            worksSeed = hash(seed ^ 0x6ae7b83dL, x, z);
            for (int i = 0; i < shelves.length; i++) shelves[i] = new Shelf(seed, x, z, i);
            for (int i = 0; i < piers.length; i++) piers[i] = new Pier(this, i);
            for (int i = 0; i < frames.length; i++) frames[i] = new GalleryFrame(hash(seed + 127L * i, x, z));
            if (x == 0 && z == 0 || x % PlateCity.PERIOD == 0 && z % PlateCity.PERIOD == 0
                    && (worksSeed & 3) == 0) {
                Pier pier = piers[3];
                Shelf shelf = shelves[6];
                int lane = DrawerCourt.lane(pier.z - pier.radius - 20);
                double wear = terrainNoise(shelf.seed, x + 80, z + lane, 32);
                boolean connected = shelf.margin(80, lane, wear) >= 0;
                court = new DrawerCourt(DECKS[6] - SHAFT_FLOOR_DEPTH, pier.x, pier.z,
                        pier.radius, pier.head[6] && connected);
            } else {
                court = null;
            }
        }

        int depth(int level, int dx, int dz, int margin, double apron, double weather) {
            int depth = SHAFT_FLOOR_DEPTH + (int) Math.round(apron * (8 + 8 * weather));
            if (level == 0) return depth;
            Shelf shelf = shelves[level];
            int freeSlope = Math.max(0, Math.min(Math.min(Math.abs(dx), Math.abs(dz)) - 6,
                    Math.max(Math.abs(dx), Math.abs(dz)) - 28));
            // One actual support per district can carry a deeper cluster of occupied chambers.
            Pier pier = piers[shelf.heavySupport];
            if (pier.head[level]) {
                int distance = Math.max(Math.abs(dx - pier.x), Math.abs(dz - pier.z));
                depth += Math.max(0, Math.min(freeSlope, Math.min(27, 48 - distance)));
            }
            if (shelf.exposed(dx, dz)) {
                int ramp = Math.max(0, shelf.setback + 20 - margin);
                depth += Math.min(freeSlope, Math.min(ramp, Math.max(0, 44 - depth)));
            }
            return depth;
        }
    }

    /** A terraced inhabited wall merges two shelves into one vertical mass. */
    private static final class GalleryFrame {
        final int orientation, offset, length, halfWidth;

        GalleryFrame(long bits) {
            orientation = (int) (bits & 3);
            offset = 38 + (int) (bits >>> 3 & 15);
            length = 44 + (int) (bits >>> 7 & 15);
            halfWidth = 8 + (int) (bits >>> 11 & 3);
        }

        void draw(Material[] out, int x, int z, int dx, int dz, int floor, int level, District district, double apron) {
            int u = (orientation & 1) == 0 ? dx : dz;
            int v = (orientation & 1) == 0 ? dz : dx;
            if ((orientation & 2) != 0) v = -v;
            int along = Math.abs(u);
            if (along > length) return;
            int cross = v - offset - Math.abs(u + 7) / 7;
            if (Math.abs(cross) > halfWidth) return;
            Shelf next = district.shelves[level + 1];
            double wear = terrainNoise(next.seed, x, z, 32);
            int margin = next.margin(dx, dz, wear);
            if (margin < 1 || next.exposed(dx, dz) && margin < next.setback) return;
            int upperBase = next.surface(x, z, apron) - district.depth(level + 1, dx, dz, margin, apron, wear);
            // Piers widen overhead. Between them a four-storey-high aperture crosses the entire wall.
            int arch = Math.max(0, 50 - along * along / 13);
            if (along <= 5) arch = Math.max(8, arch);
            int crown = floor + arch + 1;
            fill(out, floor + 1, crown - 1, AIR);
            fill(out, crown, upperBase - 1, GRAY_CONCRETE);
            if (along != length && Math.abs(cross) < halfWidth - 1) {
                for (int sill = DECKS[level] + 68; sill + 7 < upperBase; sill += 13) {
                    fill(out, sill, sill + 7, AIR);
                    if (cross == 0 && (u & 15) == 0) set(out, sill - 1, SEA_LANTERN);
                }
            } else {
                for (int sill = DECKS[level] + 68; sill + 7 < upperBase; sill += 13) {
                    set(out, sill - 1, MUD_BRICKS);
                    if (Math.floorMod(u, 13) < 8) fill(out, sill + 2, sill + 5, AIR);
                }
            }
            // A transverse service entrance stays open where the district street passes beneath.
            if (along < 5) fill(out, floor + 1, floor + 8, AIR);
            if (along > 7 && Math.abs(cross) == halfWidth) set(out, crown, BROWN_TERRACOTTA);
        }
    }

    /** Each shelf combines a battered plate, shared land necks, and clusters of subsidence. */
    private static final class Shelf {
        // Each group has broad and recessed terraces. Higher groups grow outward again.
        private static final int[] REACH = {85, 74, 63, 88, 76, 69, 90, 78, 65};
        final long seed;
        final int west, east, north, south, bevel, stain;
        final int level, face, setback, heavySupport;
        final Neck westNeck, eastNeck, northNeck, southNeck;
        final Rupture[] failures;

        Shelf(long worldSeed, int cx, int cz, int level) {
            this.level = level;
            seed = worldSeed + (level + 1) * 0x9e3779b97f4a7c15L;
            long bits = hash(seed, cx, cz);
            int reach = REACH[level];
            face = (int) (bits >>> 43 & 3);
            setback = 10 + (int) (bits >>> 45 & 7);
            heavySupport = (int) (bits >>> 48 & 3);
            west = reach + (int) (bits & 31);
            east = reach + (int) (bits >>> 5 & 31);
            north = reach + (int) (bits >>> 10 & 31);
            south = reach + (int) (bits >>> 15 & 31);
            bevel = 16 + (int) (bits >>> 20 & 31);
            stain = (int) (bits >>> 25 & 4095);
            // Each adjacent district looks up the SAME neck at their common boundary.
            westNeck = new Neck(hash(seed ^ 0x71L, cx - 128, cz), true);
            eastNeck = new Neck(hash(seed ^ 0x71L, cx + 128, cz), true);
            northNeck = new Neck(hash(seed ^ 0xe1L, cx, cz - 128), false);
            southNeck = new Neck(hash(seed ^ 0xe1L, cx, cz + 128), false);
            int age = (int) (bits >>> 39 & 3);
            failures = new Rupture[2 + age];
            for (int i = 0; i < failures.length; i++) {
                failures[i] = new Rupture(hash(seed + (i + 1) * 0xacbdL, cx, cz), age, i);
            }
        }

        int surface(int x, int z, double apron) {
            return DECKS[level] + (int) Math.round(apron * (6 + 6 * terrainNoise(seed ^ 0x5f17L, x, z, 64)));
        }

        boolean exposed(int dx, int dz) {
            if (level == 0 || Math.abs(dx) <= 10 || Math.abs(dz) <= 10) return false;
            int outward = (face & 1) == 0 ? dx : dz;
            return ((face & 2) == 0 ? outward : -outward) > 37;
        }

        int margin(int dx, int dz, double wear) {
            int mx = Math.min(west + dx, east - dx);
            int mz = Math.min(north + dz, south - dz);
            int rim = Math.min(Math.min(mx, mz), mx + mz - bevel);
            double edgeNoise = wear * 9 + ((dx >> 3 ^ dz >> 3 ^ stain) & 3) - 1.5;
            int edge = (int) Math.floor(rim + edgeNoise);
            int cross = Math.max((dx < 0 ? westNeck : eastNeck).clearance(Math.abs(dx), dz),
                    (dz < 0 ? northNeck : southNeck).clearance(Math.abs(dz), dx));
            // Leave an unbroken central spine inside each surviving neck.
            int solid = Math.max(edge, cross + (int) (wear * 3));
            if (solid < 0 || Math.max(Math.abs(dx), Math.abs(dz)) < 34) return solid;
            for (Rupture failure : failures) {
                int distance = failure.clearance(dx, dz, wear);
                solid = Math.min(solid, Math.max(distance, cross - 8));
            }
            return solid;
        }
    }

    private static final class Neck {
        final int offset, breadth;
        final boolean joined;

        Neck(long bits, boolean longitudinal) {
            offset = (int) (bits & 63) - 32;
            breadth = 11 + (int) (bits >>> 8 & 15);
            joined = longitudinal || (bits >>> 15 & 3) != 0;
        }

        int clearance(int distance, int across) {
            if (!joined) return -128;
            double t = distance / 128.0;
            double bend = t * t * (3 - 2 * t);
            return breadth + ((128 - distance) >> 3) - Math.abs(across - (int) Math.round(offset * bend));
        }
    }

    private static final class Rupture {
        final int x, z, length, width, slope;
        final boolean eastWest;

        Rupture(long bits, int age, int index) {
            int along = (int) (bits & 127) - 64;
            int across = 37 + (int) (bits >>> 7 & 63);
            if ((bits & 0x4000) != 0) across = -across;
            eastWest = (bits & 0x8000) != 0;
            x = eastWest ? along : across;
            z = eastWest ? across : along;
            // Sinkholes alternate with long, buckled fissures.
            length = (index & 1) == 0 ? 13 + age * 2 : 24 + (int) (bits >>> 17 & 15);
            width = (index & 1) == 0 ? 8 + age * 2 : 4 + age;
            slope = (int) (bits >>> 20 & 7) - 3;
        }

        int clearance(int dx, int dz, double wear) {
            int u = eastWest ? dx - x : dz - z;
            int v = eastWest ? dz - z : dx - x;
            int offset = v - u * slope / 8 - (int) (wear * 5);
            return Math.abs(u) * width / length + Math.abs(offset) - width;
        }
    }

    private static final class Pier {
        final int x, z, radius;
        final boolean[] head = new boolean[DECKS.length];
        final int baseDeck;

        Pier(District district, int index) {
            long bits = hash(district.seed + index * 0x7381L, district.x, district.z);
            x = ((index & 1) == 0 ? -1 : 1) * (48 + (int) (bits & 31));
            z = ((index & 2) == 0 ? -1 : 1) * (42 + (int) (bits >>> 5 & 31));
            radius = 12 + (int) (bits >>> 10 & 7);
            for (int i = 0; i < head.length; i++) {
                Shelf shelf = district.shelves[i];
                double wear = terrainNoise(shelf.seed, district.x + x, district.z + z, 32);
                head[i] = shelf.margin(x, z, wear) >= radius - 4;
            }
            // Where the original three decks had open sky down to the shore, start new
            // upper supports on the first suitable upper deck, never on the old ground.
            int base = -1;
            if (!head[0] && !head[1] && !head[2]) {
                base = 3;
                while (base + 1 < head.length && !head[base]) base++;
            }
            baseDeck = base;
        }

        void draw(Material[] out, int dx, int dz, int ground) {
            draw(out, dx, dz, ground, Integer.MAX_VALUE);
        }

        void draw(Material[] out, int dx, int dz, int ground, int lastDeck) {
            int u = dx - x, v = dz - z;
            int r2 = u * u + v * v, flare = radius + 13;
            if (r2 > flare * flare) return;
            int lower = baseDeck < 0 ? ground : DECKS[baseDeck];
            int r = (int) Math.ceil(Math.sqrt(r2));
            for (int i = baseDeck + 1; i < DECKS.length; i++) {
                if (lastDeck == Integer.MAX_VALUE && !head[i]) continue;
                if (lastDeck != Integer.MAX_VALUE && i > Math.max(0, lastDeck)) break;
                int floor = DECKS[i];
                // Branching capitals overlap the locally varying underside of the plate.
                int ceiling = floor - 24;
                if (r <= radius) {
                    Material skin = (u + 2 * v & 15) == 0 ? TUFF : LIGHT_GRAY_CONCRETE;
                    fill(out, lower + 1, ceiling, skin);
                    for (int y = lower + 13; y < ceiling - 5; y += 23) set(out, y, POLISHED_ANDESITE);
                } else {
                    int reach = 2 * (flare - r);
                    if (reach > 0) fill(out, ceiling - reach, ceiling, GRAY_CONCRETE);
                    if (u >= radius && u <= radius + 2 && Math.abs(v) <= 2) {
                        fill(out, lower + 1, ceiling - reach, BROWN_TERRACOTTA);
                    }
                }
                lower = floor;
            }
            if (lastDeck < 0) Arrays.fill(out, 49 - MIN_Y, out.length, AIR);
        }
    }

    private static void shaft(Material[] out, int dx, int dz, int ground) {
        int r2 = dx * dx + dz * dz;
        if (r2 > 32 * 32) return;
        int summit = DECKS[DECKS.length - 1], roof = summit + 9;
        int r = (int) Math.ceil(Math.sqrt(r2));
        if (r > 17) {
            // Spreading capitals and the massive external supply main.
            for (int deck : DECKS) {
                int ceiling = deck - SHAFT_FLOOR_DEPTH - 4;
                int reach = (32 - r) * 2;
                if (reach > 0) fill(out, ceiling - reach, ceiling, TUFF);
            }
            if (dx >= 18 && dx <= 22 && dz >= 5 && dz <= 9) {
                fill(out, ground + 1, summit + 5, BROWN_TERRACOTTA);
                for (int y = ground + 15; y < summit; y += 16) set(out, y, MUD_BRICKS);
            }
        } else {
            boolean shell = r >= 15, door = Math.abs(dx) <= 2 && dz > 0;
            for (int y = ground + 1; y <= roof; y++) {
                int band = Math.floorMod(y - DECKS[0], 160);
                boolean lowerLanding = band == 160 - SHAFT_FLOOR_DEPTH && y >= DECKS[0] - SHAFT_FLOOR_DEPTH;
                boolean upperLanding = band == 0 && y >= DECKS[0] && y <= summit;
                boolean opening = y <= ground + 6 || band >= 1 && band <= 6 && y > DECKS[0]
                        || band >= 137 && band <= 142 && y > DECKS[0] - SHAFT_FLOOR_DEPTH;
                Material material = AIR;
                if (shell && !(door && opening)) {
                    material = (y & 31) <= 1 ? POLISHED_ANDESITE : LIGHT_GRAY_CONCRETE;
                    if (dx < -7 && (dz & 7) <= 2 && (y & 31) >= 13 && (y & 31) <= 24) material = IRON_BARS;
                } else if (lowerLanding || upperLanding || y == roof) {
                    material = SMOOTH_STONE;
                }
                if (dx == 0 && dz == -1) material = (y & 7) == 0 ? SEA_LANTERN : STONE_BRICKS;
                if (dx == 0 && dz == 0) material = LADDER_SOUTH;
                set(out, y, material);
            }
        }
        // Outside flight reaches the roof hatch from the highest street.
        if (Math.abs(dx) <= 2 && dz >= -25 && dz <= -17) {
            int tread = summit + 26 + dz;
            if (Math.abs(dx) == 2) {
                if (dz == -21 || dz == -17) fill(out, summit + 1, tread - 1, POLISHED_ANDESITE);
                set(out, tread, STONE_BRICKS);
                set(out, tread + 1, IRON_BARS);
            } else {
                set(out, tread - 1, GRAY_CONCRETE);
                set(out, tread, STONE_BRICK_STAIRS_SOUTH);
                fill(out, tread + 1, tread + 3, AIR);
            }
        }
    }
}
