package city.strata;

import java.util.Arrays;
import static city.strata.Material.*;

/** Walk the completed columns, including the seams between the road and each building. */
final class SnowmeltCheck {
    private static final int TOP = 1232;
    private final Material[] blocks = new Material[1600];
    private final long seed;

    private SnowmeltCheck(long seed) { this.seed = seed; }

    static void run() {
        int mills = 0;
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            SnowmeltCheck test = new SnowmeltCheck(seed);
            test.approach();
            test.mill();
            test.nursery();
            mills += test.outskirts();
        }
        if (mills == 0) throw new AssertionError("No outlying mill in sampled districts");
        System.out.println("Snowmelt approaches, mill detour, sealed nursery and outlying collectors passed");
    }

    private void approach() {
        line(0, 16, 0, 343);
        // Two clear rows remain between the instruments and the chairs.
        for (int x = 0; x <= 11; x++) {
            walk(x, 249);
            walk(x, 250);
        }
        expect(7, TOP + 1, 248, DRIP_TIN);
        expect(9, TOP + 1, 248, DRIP_WOOD);
        expect(11, TOP + 1, 248, DRIP_STONE);
        for (int x : new int[]{8, 10}) expect(x, TOP + 1, 251, REST_SEAT);
    }

    private void mill() {
        line(0, 343, -64, 343);
        expect(-68, TOP + 1, 343, EXPOSED_CUT_COPPER);
        for (int x = -78; x >= -90; x--) expect(x, TOP, 343, AIR);
        line(-64, 343, -64, 353);
        line(-64, 353, -102, 353);
        expect(-84, TOP + 1, 353, SMOOTH_STONE_SLAB);
        line(-102, 353, -102, 343);
        line(-102, 343, -130, 343);
        expect(-114, TOP + 1, 341, FLOUR_BIN);
        expect(-122, TOP + 1, 341, KNEADING_TABLE);
        expect(-130, TOP + 1, 341, RATION_OVEN);
    }

    private void nursery() {
        line(0, 343, 80, 343);
        expect(84, TOP + 1, 343, POLISHED_BLACKSTONE);
        line(80, 343, 80, 352);
        line(80, 352, 93, 352);
        line(93, 352, 93, 343);
        line(93, 343, 107, 343);
        expect(113, TOP, 343, LIFE_PUMP);
        for (int x = 109; x <= 117; x++) for (int z = 339; z <= 347; z++) {
            int dx = Math.abs(x - 113), dz = Math.abs(z - 343);
            boolean corner = dx == 4 && dz == 4;
            Material side = corner ? WEATHERED_COPPER : dx == 4 || dz == 4 ? VIEW_LOWER : WATER;
            expect(x, TOP + 1, z, x == 109 && dz == 0 ? FEED_CHUTE : side);
            expect(x, TOP + 2, z, side == VIEW_LOWER ? VIEW_UPPER : side);
            expect(x, TOP + 3, z, corner ? SMOOTH_STONE : GLASS);
        }
    }

    private int outskirts() {
        int mills = 0;
        for (int cx = -5120; cx <= 5120; cx += 1280) {
            int cz = cx < 0 ? -1280 : 0;
            if (cx == 0) continue;
            sample(cx + 113, cz + 343);
            for (Material block : blocks)
                check(block != LIFE_PUMP, "duplicate nursery", cx + 113, 0, cz + 343);
            sample(cx - 114, cz + 341);
            int machine = Arrays.asList(blocks).indexOf(FLOUR_BIN) - 64;
            if (machine < 0) continue;
            mills++;
            expect(cx + 7, machine, cz + 248, DRIP_TIN);
            expect(cx - 130, machine, cz + 341, RATION_OVEN);
        }
        // Legacy saves must not acquire a factory, even in a new chunk.
        for (int[] point : new int[][]{{7, 248}, {-114, 341}, {113, 343}, {-1280, -937}, {0, -343}}) {
            Material[] old = new Material[blocks.length];
            Arrays.fill(old, AIR);
            int x = point[0], z = point[1];
            PlateCity.column(seed, x, z, old, PlateCity.Plan.STAGGERED);
            for (Material block : old)
                check(block != DRIP_TIN && block != FLOUR_BIN && block != LIFE_PUMP, "legacy leak", x, 0, z);
            if (z == -343) {
                sample(x, z);
                check(Arrays.equals(old, blocks), "unrelated avenue changed", x, TOP, z);
            }
        }
        return mills;
    }

    private void line(int x, int z, int endX, int endZ) {
        if (x != endX && z != endZ) throw new AssertionError("Expected an axial walk");
        int dx = Integer.signum(endX - x), dz = Integer.signum(endZ - z);
        while (true) {
            for (int i = -1; i <= 1; i++) walk(x + i * dz, z + i * dx);
            if (x == endX && z == endZ) return;
            x += dx;
            z += dz;
        }
    }

    private void walk(int x, int z) {
        sample(x, z);
        Material floor = at(TOP), feet = at(TOP + 1);
        check(floor != AIR && floor != WATER && (feet == AIR || feet == SNOW || feet == SMOOTH_STONE_SLAB)
                && at(TOP + 2) == AIR && at(TOP + 3) == AIR, "blocked journey", x, TOP, z);
    }

    private void expect(int x, int y, int z, Material block) {
        sample(x, z);
        check(at(y) == block, "expected " + block + ", found " + at(y), x, y, z);
    }

    private void sample(int x, int z) {
        Arrays.fill(blocks, AIR);
        Snowmelt.column(seed, x, z, blocks);
    }

    private Material at(int y) { return blocks[y + 64]; }

    private void check(boolean ok, String feature, int x, int y, int z) {
        CityAccessCheck.require(ok, feature, seed, x, y, z);
    }
}
