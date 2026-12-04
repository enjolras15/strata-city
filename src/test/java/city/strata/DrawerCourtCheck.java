package city.strata;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static city.strata.Material.*;

/** Compares the finished blocks, including later generation passes at the two junctions. */
final class DrawerCourtCheck {
    private static final int FLOOR = 1048;
    private static final int LOW = FLOOR - 32;
    private static final int HIGH = FLOOR + 34;

    private record Point(int x, int z) {}

    // Layout seeds after the 1.20.1 world-seed -> stratacity:strata splitter.
    private record Site(long worldSeed, long layoutSeed, int lane, int cut, boolean suitable) {}
    private static final Site PRIMARY = new Site(271828, 7211213509329551183L, 26, 36, true);
    private static final Site NARROW = new Site(3, -3463058834708277964L, 24, 40, false);

    static void run() {
        int firstEnd = checkSite(PRIMARY);
        int secondEnd = checkSite(new Site(314159, -8253866997109304528L, 33, 41, true));
        int thirdEnd = checkSite(new Site(161803, 693291047359495389L, 27, 41, true));
        if (firstEnd == secondEnd && secondEnd == thirdEnd) {
            throw new AssertionError("wall ends repeat relative to the exit across all three seeds");
        }
        checkSite(NARROW);
        checkLimit();
    }

    private static int checkSite(Site site) {
        World damaged = new World(site.layoutSeed, true, true);
        World plain = new World(site.layoutSeed, false, true);
        World intact = new World(site.layoutSeed, true, false);
        int lane = site.lane, cut = site.cut;
        for (World world : new World[]{damaged, plain, intact}) {
            world.walk(0, 20, 8, 20);
            world.walk(8, 20, 8, lane);
            world.walk(8, lane, cut - 8, lane);
            world.walk(cut + 8, lane, 80, lane);
            world.walk(80, lane, 80, 12);
        }

        intact.walk(cut - 8, lane, cut + 8, lane);
        for (World world : new World[]{damaged, plain}) {
            for (int z = lane - 3; z < lane + 8; z++) {
                world.require(!world.canStand(cut, z), "alternative crossing ahead of maintenance ledge", cut, FLOOR, z);
            }
            int consecutiveMissing = 0, longestGap = 0;
            for (int x = cut - 7; x <= cut + 7; x++) {
                consecutiveMissing = world.canStand(x, lane) ? 0 : consecutiveMissing + 1;
                longestGap = Math.max(longestGap, consecutiveMissing);
            }
            world.require(longestGap >= 5, "straight walk still usable or gap jumpable", cut, FLOOR, lane);
            world.walk(cut - 8, lane, cut - 8, lane + 8);
            world.walk(cut - 8, lane + 8, cut + 8, lane + 8);
            world.walk(cut + 8, lane + 8, cut + 8, lane);
            checkReveal(site, world);
            // The ordinary inspection garden supplies water, support, and an actual intake
            // even in the control where no signature wall was requested.
            world.require(world.at(cut, FLOOR - 5, lane + 13) == SEA_LANTERN, "missing intake", cut, FLOOR - 5, lane + 13);
            checkWaterCourse(world, cut, lane);
        }

        for (int x = 8; x <= 80; x++) {
            intact.require(!intact.seesIntake(x, lane, cut, lane + 13), "intake visible on intact road", x, FLOOR, lane);
        }
        return checkPanelsAndControls(site, damaged, plain, intact);
    }

    private static void checkWaterCourse(World world, int cut, int lane) {
        int elbow = cut + 11, drop = cut - 4;
        for (int x = 77; x >= elbow; x--) world.expect(x, FLOOR + 1, lane + 11, WATER);
        for (int z = lane + 11; z <= lane + 14; z++) world.expect(elbow, FLOOR + 1, z, WATER);
        for (int x = elbow; x >= drop; x--) world.expect(x, FLOOR + 1, lane + 14, WATER);
        for (int y = FLOOR; y >= FLOOR - 6; y--) world.expect(drop, y, lane + 14, FALLING_WATER);
        world.expect(drop, FLOOR - 7, lane + 14, WATER);
        world.expect(drop, FLOOR - 7, lane + 13, WATER);
        if (world.seed == PRIMARY.layoutSeed) {
            // The transverse girder from the freight floor must actually meet the surviving pier.
            for (int z = lane; z < 32; z++) {
                world.require(world.at(52, FLOOR - 3, z) != AIR, "unsupported girder", 52, FLOOR - 3, z);
            }
            Material[] original = CityAccessCheck.column(world.seed, 52, 38);
            for (int y = FLOOR - 10; y <= FLOOR; y++) {
                world.require(original[y + 64] != AIR && world.at(52, y, 38) == original[y + 64],
                        "existing load-bearing pier was severed", 52, y, 38);
            }
        }
    }

    private static int checkPanelsAndControls(Site site, World damaged, World plain, World intact) {
        int lane = site.lane, cut = site.cut;
        int panels = 0, openable = 0, lastPanel = -1;
        for (int z = 18; z <= lane + 16; z++) {
            for (int x = 7; x <= 81; x++) {
                for (int y = FLOOR + 1; y <= FLOOR + 10; y++) {
                    Material a = damaged.at(x, y, z), b = plain.at(x, y, z);
                    boolean panel = a == DRAWER_CLOSED || a == DRAWER_OPENABLE;
                    if (panel) {
                        panels++;
                        lastPanel = Math.max(lastPanel, x);
                        if (a == DRAWER_OPENABLE) openable++;
                        damaged.require(intact.at(x, y, z) == a, "damage moved a drawer", x, y, z);
                    }
                    plain.require(b != DRAWER_CLOSED && b != DRAWER_OPENABLE, "drawer in ordinary district", x, y, z);
                }
                // Everything outside the single cut is the same in the intact comparison,
                // including both real corridor junctions, equipment and the drainage channel.
                Point column = new Point(x, z);
                Material[] withBreak = damaged.samples.get(column);
                if (Math.abs(x - cut) > 7 || Math.abs(z - lane) > 3) {
                    Material[] beforeBreak = intact.samples.computeIfAbsent(column, intact::sample);
                    damaged.require(Arrays.equals(withBreak, beforeBreak), "break moved unrelated geometry", x, FLOOR, z);
                }
                if (!site.suitable) {
                    damaged.require(Arrays.equals(withBreak, plain.samples.get(column)),
                            "unsuitable plot differs from ordinary district", x, FLOOR, z);
                }
            }
        }
        if (site.suitable) {
            Point handle = new Point(18, lane + 3);
            damaged.require(Arrays.equals(damaged.samples.get(handle), damaged.sample(handle)),
                    "drawer changed after sampling other variants", handle.x, FLOOR + 2, handle.z);
            damaged.require(openable > 0 && openable * 10 < panels, "expected sparse working drawers", 18, FLOOR + 2, lane + 3);
        }
        System.out.printf("World %d: %d drawer panel blocks (%d operable), intact road and maintenance detour passed%n",
                site.worldSeed, panels, openable);
        return lastPanel;
    }

    private static void checkReveal(Site site, World world) {
        int lane = site.lane, cut = site.cut;
        for (int x = 8; x <= cut - 8; x++) {
            world.require(!world.seesIntake(x, lane, cut, lane + 13), "intake already exposed on approach", x, FLOOR + 2, lane);
        }
        for (int z = lane; z <= lane + 8; z++) {
            world.require(!world.seesIntake(cut - 8, z, cut, lane + 13), "intake visible before reaching ledge", cut - 8, FLOOR, z);
        }
        world.require(world.seesIntake(cut, lane + 8, cut, lane + 13), "intake hidden from inspection ledge", cut, FLOOR + 2, lane + 8);
    }

    private static void checkLimit() {
        // Sample outside the district, plus sea and other tiers in modified columns.
        for (Point p : new Point[]{new Point(8, 20), new Point(36, 26), new Point(80, 18),
                new Point(264, 20), new Point(-176, 18)}) {
            Material[] reference = CityAccessCheck.column(PRIMARY.layoutSeed, p.x, p.z);
            Material[] result = new Material[1600];
            Arrays.fill(result, AIR);
            City.column(PRIMARY.layoutSeed, p.x, p.z, result, true, true);
            for (int i = 0; i < result.length; i++) {
                int y = i - 64;
                if (p.x > 128 || p.x < -128 || y < LOW || y > HIGH) {
                    CityAccessCheck.require(result[i] == reference[i], "outside trial", PRIMARY.layoutSeed, p.x, y, p.z);
                }
            }
        }
    }

    private static final class World {
        final long seed;
        final boolean walls, broken;
        final Map<Point, Material[]> samples = new HashMap<>();

        World(long seed, boolean walls, boolean broken) {
            this.seed = seed;
            this.walls = walls;
            this.broken = broken;
        }

        Material[] sample(Point point) {
            Material[] blocks = new Material[1600];
            Arrays.fill(blocks, AIR);
            City.column(seed, point.x, point.z, blocks, walls, broken);
            return Arrays.copyOfRange(blocks, LOW + 64, HIGH + 65);
        }

        Material at(int x, int y, int z) {
            Material[] band = samples.computeIfAbsent(new Point(x, z), this::sample);
            return band[y - LOW];
        }

        void expect(int x, int y, int z, Material material) {
            require(at(x, y, z) == material, "expected " + material, x, y, z);
        }

        boolean canStand(int x, int z) {
            Material support = at(x, FLOOR, z);
            return support != AIR && support != WATER && support != FALLING_WATER
                    && support != CHAIN && support != IRON_BARS && support != LADDER_SOUTH
                    && at(x, FLOOR + 1, z) == AIR && at(x, FLOOR + 2, z) == AIR;
        }

        void walk(int x, int z, int endX, int endZ) {
            if (endX != x && endZ != z) throw new IllegalArgumentException("expected axis-aligned walkway");
            while (true) {
                require(canStand(x, z), "missing walking surface", x, FLOOR, z);
                if (x == endX && z == endZ) return;
                x += Integer.compare(endX, x);
                z += Integer.compare(endZ, z);
            }
        }

        // First-person eye to the top of the lower intake, sampled through the final voxels.
        boolean seesIntake(int x, int z, int targetX, int targetZ) {
            double eyeY = FLOOR + 1 + 1.62, targetY = 1043.9;
            int steps = 16 * (1 + Math.max(Math.abs(targetX - x), Math.abs(targetZ - z)));
            for (int i = 0; i < steps; i++) {
                double t = (double) i / steps;
                int bx = (int) Math.floor(x + 0.5 + (targetX - x) * t);
                int bz = (int) Math.floor(z + 0.5 + (targetZ - z) * t);
                int by = (int) Math.floor(eyeY + (targetY - eyeY) * t);
                if (bx == targetX && bz == targetZ && by == 1043) break;
                Material m = at(bx, by, bz);
                if (m != AIR && m != WATER && m != FALLING_WATER && m != CHAIN && m != IRON_BARS) return false;
            }
            return true;
        }

        void require(boolean condition, String what, int x, int y, int z) {
            CityAccessCheck.require(condition, what + " walls=" + walls + " broken=" + broken, seed, x, y, z);
        }
    }
}
