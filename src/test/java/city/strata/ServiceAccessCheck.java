package city.strata;

import java.util.Arrays;

import static city.strata.Material.*;

/** Walk the generated maintenance loop with two blocks of headroom. */
final class ServiceAccessCheck {
    private static final int WIDTH = 87;
    private static final int DEPTH = 51;
    private static final int MIN_Z = -22;
    private static final int BAND = 22;
    private static final int SLICE = WIDTH * DEPTH;
    private static final int[] DX = {1, -1, 0, 0};
    private static final int[] DZ = {0, 0, 1, -1};

    private final Material[][] columns = new Material[SLICE][];
    private final int[] queue = new int[SLICE * BAND];
    private final boolean[] visited = new boolean[queue.length];
    private final long seed;
    private final int originX, originZ;
    private int baseY, queued;

    private ServiceAccessCheck(long seed, int originX, int originZ, boolean plateCity) {
        this.seed = seed;
        this.originX = originX;
        this.originZ = originZ;
        for (int z = MIN_Z; z < MIN_Z + DEPTH; z++) {
            for (int x = 0; x < WIDTH; x++) {
                if (plateCity) {
                    Material[] column = new Material[1600];
                    Arrays.fill(column, Material.AIR);
                    PlateCity.column(seed, x + originX, z + originZ, column);
                    columns[index(x, z)] = column;
                } else {
                    columns[index(x, z)] = CityAccessCheck.column(seed, x + originX, z + originZ);
                }
            }
        }
    }

    static void run() {
        for (int region = 0; region < 3; region++) {
            ServiceAccessCheck check = new ServiceAccessCheck(region == 0 ? 7211213509329551183L : -813L,
                    region == 2 ? -1280 : region * -256, region == 2 ? 1280 : region * 256, region == 2);
            for (int tier = 0; tier < 9; tier++) {
                check.walk(112 + 160 * tier - 24);
            }
        }
    }

    private static int index(int x, int z) {
        return x + (z - MIN_Z) * WIDTH;
    }

    private Material block(int x, int y, int z) {
        return columns[index(x, z)][baseY + y + 64];
    }

    private static boolean clear(Material material) {
        return material == AIR || material == LADDER_SOUTH;
    }

    private boolean stand(int x, int y, int z) {
        Material feet = block(x, y, z), below = block(x, y - 1, z);
        if (!clear(feet) || !clear(block(x, y + 1, z))) return false;
        return feet == LADDER_SOUTH || below != AIR && below != WATER && below != CHAIN && below != IRON_BARS;
    }

    private void visit(int x, int y, int z) {
        if (x < 0 || x >= WIDTH || z < MIN_Z || z >= MIN_Z + DEPTH || y < 0 || y >= BAND) return;
        int id = index(x, z) + y * SLICE;
        if (!visited[id] && stand(x, y, z)) {
            visited[id] = true;
            queue[queued++] = id;
        }
    }

    private void walk(int floor) {
        baseY = floor - 3;
        Arrays.fill(visited, false);
        queued = 0;
        visit(0, 4, 24);
        for (int next = 0; next < queued; next++) {
            int id = queue[next];
            int y = id / SLICE, x = id % WIDTH, z = id % SLICE / WIDTH + MIN_Z;
            if (block(x, y, z) == LADDER_SOUTH || block(x, y - 1, z) == LADDER_SOUTH) {
                visit(x, y + 1, z);
                visit(x, y - 1, z);
            }
            for (int i = 0; i < DX.length; i++) {
                int nx = x + DX[i], nz = z + DZ[i];
                if (nx < 0 || nx >= WIDTH || nz < MIN_Z || nz >= MIN_Z + DEPTH) continue;
                visit(nx, y, nz);
                if (clear(block(nx, y + 1, nz))) visit(nx, y - 1, nz);
                if (clear(block(x, y + 2, z))) visit(nx, y + 1, nz);
            }
        }
        accessible(30, floor + 1, 0, "district entrance");
        accessible(58, floor + 3, 0, "pipe interior");
        accessible(70, floor + 12, 0, "pipe crown");
        accessible(42, floor + 12, 11, "gallery return");
        accessible(39, floor + 1, 11, "crew room door");
        for (int y = 3; y <= 12; y++) {
            checkLadder(70, floor + y, 0);
        }
        for (int y = 1; y <= 12; y++) {
            checkLadder(42, floor + y, 11);
        }
        for (int x = 45; x <= 71; x++) {
            accessible(x, floor + 12, 11, "clear walk along gallery roof");
        }
        for (int z = 1; z <= 11; z++) {
            accessible(70, floor + 12, z, "crosswalk to pipe");
        }
    }

    private void checkLadder(int x, int y, int z) {
        boolean supported = block(x, y - baseY, z) == LADDER_SOUTH
                && !clear(block(x, y - baseY, z - 1));
        CityAccessCheck.require(supported, "supported service ladder", seed, originX + x, y, originZ + z);
    }

    private void accessible(int x, int y, int z, String target) {
        CityAccessCheck.require(visited[index(x, z) + (y - baseY) * SLICE], target, seed, originX + x, y, originZ + z);
    }
}
