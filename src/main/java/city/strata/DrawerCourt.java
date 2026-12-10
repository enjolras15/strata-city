package city.strata;

import java.util.Arrays;
import static city.strata.Material.*;

/** One shoulder of the seventh foundation, on beams between the freight gallery and the works. */
final class DrawerCourt {
    private final int floor;
    private final int lane;
    private final int joint;
    private final int clearance;
    private final int pierX, pierZ, radius;
    private final boolean acceptsWall;

    DrawerCourt(int worldFloor, int pierX, int pierZ, int radius, boolean supported) {
        floor = worldFloor + 64;
        this.pierX = pierX;
        this.pierZ = pierZ;
        this.radius = radius;
        // Reserve the open strip from the existing works (south edge z=20) to the pier's north face.
        clearance = pierZ - radius - 20;
        lane = lane(clearance);
        joint = pierX - 16;
        acceptsWall = supported && clearance >= 12;
    }

    static int lane(int clearance) {
        return 20 + Math.max(4, Math.min(13, clearance / 2));
    }

    boolean hasWallSite() { return acceptsWall; }
    int lane() { return lane; }
    int lastPanelX() { return joint - 12; }

    int panelHeight(int x, int q) {
        if (q == 3 && x >= 13 && x <= lastPanelX()) return 6;
        if (q == 7 && x >= (clearance >= 20 ? 22 : 12)
                && x <= lastPanelX() + (clearance >= 20 ? 1 : -3)) return 8;
        return 0;
    }

    void draw(Material[] b, int x, int z, boolean requestWall, boolean broken) {
        if (x < 4 || x > 84 || z < 18 || z > lane + 16) return;
        int dx = x - pierX, dz = z - pierZ;
        boolean onPier = dx * dx + dz * dz <= radius * radius;
        Material[] pierCore = onPier ? Arrays.copyOfRange(b, floor - 10, floor + 1) : null;
        drawShoulder(b, x, z, requestWall, broken);
        if (onPier) {
            // The conduit passes over the capital. Replacing the old bearing with its basin
            // would sever the column just where its load enters the next foundation.
            for (int i = 0; i < pierCore.length; i++) {
                if (pierCore[i] != AIR) b[floor - 10 + i] = pierCore[i];
            }
        }
        if (x <= 29 && z >= 18 && z <= 22) {
            // The inner wall can reach the existing gallery in the narrowest districts.
            // Its door has to preserve the lateral approach from the central shaft.
            b[floor] = POLISHED_ANDESITE;
            fill(b, 1, 4, AIR);
        }
    }

    private void drawShoulder(Material[] b, int x, int z, boolean requestWall, boolean broken) {
        int q = z - lane;
        boolean entrance = Math.abs(x - 8) <= 2;
        boolean exit = Math.abs(x - 80) <= 2;
        if (q < -4) {
            // Two independently anchored passages lead out of the room, even on rejected sites.
            if ((entrance && z >= 20) || exit) passage(b, x, z);
            return;
        }
        if (q > 15) return;

        int atJoint = x - joint;
        int distance = Math.abs(atJoint);
        boolean solidEdge = x == 4 || x == 84 || q == 15 || q == -4 && !entrance && !exit;
        fill(b, 1, 14, AIR);
        // Massive strip footings hold the two surviving wings. The collector runs under their joint.
        // A transverse girder lands on the existing southeast pier head, tying the outer
        // wing into the old structure. Retain existing lower masonry everywhere except the cut.
        if (Math.abs(x - pierX) <= 1 && q >= -2) fill(b, -8, -2, POLISHED_BASALT);
        if (distance >= 7 && (q == -2 || q == 3 || q == 7)) {
            fill(b, -9, -2, q == 3 ? POLISHED_BASALT : DEEPSLATE_TILES);
        }
        fill(b, -2, -1, GRAY_CONCRETE);
        b[floor] = (x % 8 == 0 || q == -2) ? POLISHED_ANDESITE : SMOOTH_STONE;

        if (solidEdge) {
            fill(b, -8, 12, q == 15 ? TUFF : GRAY_CONCRETE);
            if ((x & 7) <= 1 || (z & 7) <= 1) fill(b, 8, 12, POLISHED_ANDESITE);
        }
        // A tall daylight slot above the loading court, separated from the next foundations.
        boolean openRoof = q > 0 && q < 11 && x > 11 && x < joint - 7 && !solidEdge;
        if (openRoof) {
            fill(b, 13, 34, AIR);
            if ((x + 2) % 13 == 0) fill(b, 16, 18, DEEPSLATE_TILES);
        } else {
            fill(b, 13, 14, GRAY_CONCRETE);
            if (Math.floorMod(x - joint, 9) <= 1) fill(b, 11, 12, POLISHED_BASALT);
        }
        if (!solidEdge && q == -2 && Math.floorMod(x - 8, 11) == 0) b[floor + 11] = SEA_LANTERN;
        if (solidEdge) return;

        if (x <= joint - 11) {
            loadCourt(b, x, q, requestWall && acceptsWall);
        }
        if (distance <= 11) crossing(b, atJoint, q, broken);
        drain(b, x, q);
    }

    private void drain(Material[] b, int x, int q) {
        // The raised trough skirts the pier on its existing upper bearing. At the elbow
        // the channel follows the far wall, then drops just west of the collector.
        int elbow = joint + 11, drop = joint - 4;
        boolean trough = x >= elbow && x <= 77 && q == 11
                || x == elbow && q >= 11 && q <= 14
                || x >= drop && x <= elbow && q == 14;
        if (trough) {
            b[floor] = POLISHED_BASALT;
            b[floor + 1] = WATER;
            if (x == drop && q == 14) {
                fill(b, -6, 0, FALLING_WATER);
                b[floor - 7] = WATER;
            }
        } else {
            boolean rim = x >= elbow && x <= 78 && (q == 10 || q == 12)
                    || x == 78 && q == 11
                    || (x == elbow - 1 || x == elbow + 1) && q >= 11 && q <= 14
                    || x >= drop - 1 && x <= elbow + 1 && q == 13
                    || x == drop - 1 && q == 14;
            if (rim) b[floor + 1] = EXPOSED_CUT_COPPER;
        }
        // At this end the submerged side of the downpipe opens directly into the cistern.
        if (x == drop && q == 13) b[floor - 7] = WATER;
    }
    private void passage(Material[] b, int x, int z) {
        fill(b, -1, 0, POLISHED_ANDESITE);
        fill(b, 1, 6, AIR);
        if ((x == 6 || x == 10 || x == 78 || x == 82) && z > 20) {
            fill(b, 1, 6, STONE_BRICKS);
        }
        b[floor + 7] = GRAY_CONCRETE;
    }

    private void loadCourt(Material[] b, int x, int q, boolean wall) {
        int rowEnd = joint - 12;
        if (wall) {
            // The line behind the first row either stops short or leaves a gap at its entrance end.
            int height = panelHeight(x, q);
            if (height == 0) return;
            fill(b, -4, 0, POLISHED_BASALT);
            fill(b, 1, height, DRAWER_CLOSED);
            if (q == 3 && x == 18) b[floor + 2] = DRAWER_OPENABLE;
            b[floor + height + 1] = POLISHED_ANDESITE;
        } else if (q == 5 && x >= 12 && x <= rowEnd) {
            // A narrow landing takes the smaller footprint without obstructing the through lane.
            b[floor] = EXPOSED_CUT_COPPER;
            if (x % 9 == 4) {
                fill(b, 1, 2, POLISHED_BASALT);
                b[floor + 3] = IRON_BARS;
            }
        }
    }

    private void crossing(Material[] b, int u, int q, boolean broken) {
        int distance = Math.abs(u);
        // A covered lower cistern. The central viewing notch is in its side, on the inspection ledge.
        if (q >= 10) {
            if (distance <= 9) {
                fill(b, -9, -8, DEEPSLATE_TILES);
                fill(b, -7, -1, AIR);
                if (q == 14 || distance == 9) fill(b, -7, 0, STONE_BRICKS);
                else b[floor - 7] = WATER;
                if (distance <= 1 && q == 13) {
                    fill(b, -7, -6, POLISHED_BASALT);
                    b[floor - 5] = u == 0 ? SEA_LANTERN : IRON_BARS;
                }
                boolean notch = distance <= 2 && q <= 13;
                if (notch) b[floor] = AIR;
                else b[floor] = POLISHED_ANDESITE;
                if (q == 10 && !notch) fill(b, 1, 3, STONE_BRICKS);
            }
            return;
        }

        // Behind the lintel at q=4, the covered intake is hidden from the freight road.
        if (q == 4 && distance <= 6) {
            fill(b, -8, 6, DEEPSLATE_TILES);
            b[floor + 5] = BROWN_TERRACOTTA;
            return;
        }
        if (q == 8 || q == 9) {
            fill(b, -2, -1, POLISHED_BASALT);
            b[floor] = EXPOSED_CUT_COPPER;
            if (q == 9 && distance <= 2) {
                // The lip is recessed by one block so an eye on the copper ledge sees the drain below.
                fill(b, -7, 0, AIR);
            } else if (q == 9 && distance <= 5) {
                b[floor + 1] = IRON_BARS;
            }
            return;
        }
        // The former road bridges the same inspection trench in the undamaged control.
        boolean overTrench = distance <= 5 && q >= -3 && q <= 7;
        if (!overTrench) {
            if (distance >= 7 && distance <= 9 && q >= 2 && q <= 7) {
                b[floor] = POLISHED_BASALT;
            }
            return;
        }
        fill(b, -10, 0, AIR);
        if (q >= -2 && q <= 2) {
            int tornEdge = 3 + Math.floorMod(q + 1, 3);
            if (!broken || distance > tornEdge) {
                fill(b, -2, -1, distance == tornEdge + 1 && broken ? TUFF : DEEPSLATE_TILES);
                b[floor] = broken && distance == tornEdge + 1 ? CRACKED_STONE_BRICKS : SMOOTH_STONE;
            }
        }
    }

    private void fill(Material[] b, int from, int to, Material material) {
        Arrays.fill(b, floor + from, floor + to + 1, material);
    }
}
