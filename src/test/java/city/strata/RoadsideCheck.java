package city.strata;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import static city.strata.Material.*;
import static city.strata.Roadside.*;

/** Check the composed columns rather than standalone scenery. Each old tower street
 * is walked in its actual direction, with a full transition into and out of any bend. */
final class RoadsideCheck {
    private final long seed;
    private final Material[] column = new Material[1600];
    private final EnumSet<Kind> visited = EnumSet.noneOf(Kind.class);
    private int top;

    private RoadsideCheck(long seed) { this.seed = seed; }

    static void run() {
        for (long seed : new long[]{7211213509329551183L, -8253866997109304528L, 693291047359495389L}) {
            RoadsideCheck check = new RoadsideCheck(seed);
            check.district(0, 0);
            check.district(-1280, -1280);
            if (check.visited.size() != Kind.values().length) throw new AssertionError(check.visited);
        }
        System.out.println("Roadside walks, circuit spacing and three-wide driving lines passed on six districts");
    }

    private void district(int x, int z) {
        TowerNetwork towers = TowerNetwork.at(seed, x, z);
        var spans = Roadside.at(seed, x, z).spans();
        if (x == 0 && z == 0) {
            top = PlateCity.deck(7);
            long court = City.hash(City.hash(seed, 0, 0), 7, 172);
            int tap = (court & 4) == 0 ? 19 : -19, row = (court & 8) == 0 ? 66 : 95;
            sample(tap, row);
            check(block(0) == WATER && block(1) == FALLING_WATER, "lost wash court", tap, row);
        }
        boolean[] walk = new boolean[9];
        for (Span span : spans) {
            top = PlateCity.deck(span.level() - 1);
            visited.add(span.kind());
            if (span.kind() == Kind.WALK) {
                walk[span.level() - 1] = true;
                sidePath(span);
            } else if (span.kind() == Kind.DIVERSION) {
                check(at(span, 0, 0, 0) == AIR, "damaged road intact", span.x(), span.z());
                for (int s = -39; s < 39; s++)
                    check(Math.abs(span.shift(s) - span.shift(s + 1)) <= 1, "step in bend", span.x(), span.z());
            } else if (span.kind() == Kind.RELAY) {
                for (int end : new int[]{-34, 34})
                    check(at(span, end, 4, 2) == DYNAMO, "flywheel", span.x(), span.z());
                for (int s = -30; s <= 30; s += 6)
                    check(at(span, s, 4, 2) == RELAY_LAMP, "interrupted row", span.x(), span.z());
            } else if (span.kind() == Kind.MUSIC) {
                int notes = 0;
                for (int s = -25; s <= 25; s += 5) if (at(span, s, 0, 0) == CHIME_PLATE) notes++;
                check(notes >= 9, "missing keys", span.x(), span.z());
            }
        }
        for (int level = 0; level < 9; level++) {
            top = PlateCity.deck(level);
            if (x == 0 && z == 0) check(walk[level], "missing layer walk", x, z);
            var a = towers.arrival(level);
            if (a == null) continue;
            int l = level + 1;
            List<Span> pieces = spans.stream().filter(p -> p.level() == l && p.kind() == Kind.DIVERSION).toList();
            if (level == 8) {
                int bend = LayerJourney.district(seed, x, z, level).z();
                leg(a.x(), a.z(), a.x(), bend, true, false, pieces);
            } else if (towers.street(level) != null) {
                var b = towers.departure(level);
                int bend = towers.street(level).bendZ;
                leg(a.x(), a.z(), a.x(), bend, true, false, pieces);
                leg(a.x(), bend, b.x(), bend, false, false, pieces);
                leg(b.x(), bend, b.x(), b.z(), false, true, pieces);
            }
        }
    }

    private void leg(int x, int z, int endX, int endZ, boolean startTower, boolean endTower, List<Span> bends) {
        int dx = Integer.signum(endX - x), dz = Integer.signum(endZ - z);
        int length = Math.abs(endX - x) + Math.abs(endZ - z);
        for (int i = startTower ? 16 : 0; i <= length - (endTower ? 16 : 0); i++) {
            int px = x + dx * i, pz = z + dz * i, offset = 0;
            for (Span bend : bends) {
                if ((px - bend.x()) * dz == (pz - bend.z()) * dx)
                    offset = bend.side() * bend.shift((px - bend.x()) * dx + (pz - bend.z()) * dz);
            }
            for (int w = offset - 1; w <= offset + 1; w++) {
                int tx = px - dz * w, tz = pz + dx * w;
                sample(tx, tz);
                clear(tx, tz, 0, 3);
            }
        }
    }

    private void sidePath(Span span) {
        int level = span.level();
        boolean wet = level == 1 || level == 2 || level == 5;
        boolean high = level == 6 || level >= 8;
        int turn = wet ? 28 : high ? 30 : 21;
        int sidewalk = wet ? 13 : high ? 14 : 17;
        for (int s = -turn; s <= turn; s++) {
            int half = level == 5 ? Math.min(14, Math.max(0, 26 - Math.abs(s))) : 0;
            for (int u = Math.abs(s) == turn ? 0 : sidewalk; u <= sidewalk; u++) {
                int x = span.worldX(s, u), z = span.worldZ(s, u);
                sample(x, z);
                clear(x, z, half / 2 + half % 2, 2);
                if ((half & 1) == 1) check(block(half / 2 + 1) == SMOOTH_STONE_SLAB, "ramp", x, z);
            }
        }
    }

    private Material at(Span span, int s, int u, int h) {
        sample(span.worldX(s, u), span.worldZ(s, u));
        return block(h);
    }

    private void sample(int x, int z) {
        Arrays.fill(column, AIR);
        Roadside.column(seed, x, z, column);
    }

    private Material block(int h) { return column[top + 64 + h]; }

    private void clear(int x, int z, int h, int height) {
        Material floor = block(h);
        check(floor != AIR && floor != WATER && floor != FALLING_WATER, "floor", x, z);
        for (int i = 1; i <= height; i++) {
            Material m = block(h + i);
            if (m != AIR && !(i == 1 && m == SNOW)) check(false, "obstruction " + m, x, z);
        }
    }

    private void check(boolean pass, String what, int x, int z) {
        CityAccessCheck.require(pass, what, seed, x, top, z);
    }
}
