package city.strata;

import java.util.ArrayList;
import java.util.List;
import static city.strata.City.*;
import static city.strata.Material.*;
import static city.strata.PlateCity.*;

/** A journey is planned along the actual approaches to the transfer towers.
 * Stations keep their old footprints. Both directions share one occupied street. */
final class Roadside {
    enum Kind { WALK, DIVERSION, RELAY, MUSIC, WINDOW, SILENCE }

    // The local frame follows the old road. Positive u is the public side of the works.
    record Span(int level, Kind kind, int x, int z, int dx, int dz, int side, long key) {
        int worldX(int s, int u) { return x + s * dx - u * dz * side; }
        int worldZ(int s, int u) { return z + s * dz + u * dx * side; }
        int shift(int s) {
            return kind == Kind.DIVERSION ? Math.min(10, Math.max(0, (30 - Math.abs(s)) / 2)) : 0;
        }

        void draw(Material[] out, int px, int pz) {
            int s = (px - x) * dx + (pz - z) * dz;
            int u = ((pz - z) * dx - (px - x) * dz) * side;
            if (Math.abs(s) > 39 || Math.abs(u) > 23) return;
            int y = deck(level - 1);
            if (kind != Kind.WALK) {
                RoadSection.draw(out, this, s, u, y);
                return;
            }

            int d = Math.abs(u);
            fill(out, y - 3, y - 1, POLISHED_BASALT);
            fill(out, y + 1, y + 80, AIR);
            if (d > 3) set(out, y, (hash(key, s >> 2, u >> 2) & 7) == 0 ? TUFF : POLISHED_ANDESITE);
            else if (d == 3) set(out, y, s % 8 == 0 ? OXIDE_BEAM : RIVET_PLATE);
            int turn = switch (level) {
                case 1, 2, 5 -> 28;
                case 3, 4, 7 -> 21;
                default -> 30;
            };
            if (Math.abs(s) == turn && u >= 1 && u <= 3) set(out, y, u == 3 ? CAGED_LAMP : EXPOSED_CUT_COPPER);
            switch (level) {
                case 1, 2, 5 -> WaterwayWalk.draw(out, key, level, s, u, y);
                case 3, 4, 7 -> SideStreet.draw(out, key, level, s, u, y);
                case 6, 8, 9 -> SkyWalk.draw(out, key, level, s, u, y);
            }
        }
    }

    private static final ThreadLocal<Roadside> LAST = new ThreadLocal<>();
    private final long seed;
    private final int cx, cz;
    private final ArrayList<Span> spans = new ArrayList<>();
    // Sparse lookup by 64-block squares, so a column never scans the whole district.
    private record Entry(Span span, Entry next) {}
    private static final int SIDE = PERIOD / 64;
    private final Entry[] squares = new Entry[SIDE * SIDE];

    private Roadside(long seed, int cx, int cz) {
        this.seed = seed;
        this.cx = cx;
        this.cz = cz;
        TowerNetwork towers = TowerNetwork.at(seed, cx, cz);
        for (int i = 0; i < 8; i++) {
            Avenue street = towers.street(i);
            if (street == null) continue;
            var a = towers.arrival(i);
            var b = towers.departure(i);
            var site = LayerJourney.district(seed, cx, cz, i);
            int east = Integer.signum(b.x() - a.x());
            int bend = street.bendZ;
            int level = i + 1;
            // Leave at least forty blocks to the tower and a turning apron at the bend.
            // Plan from the district entrance outwards, not by generation order.
            boolean reverse = (cx != 0 || cz != 0) && (hash(seed - level, cx, cz) & 1) != 0;
            int used = approach(level, reverse ? a : b, bend, !reverse, 0);
            used = approach(level, reverse ? b : a, bend, reverse, used);
            int clearance = level == 3 && (cx != 0 || cz != 0) ? 121 : 89;
            int length = Math.abs(b.x() - a.x());
            for (int t = 68; t <= length - 68; t += 128) {
                int x = a.x() + east * t;
                if (level != 8 && Math.abs(x - site.x()) < clearance + 39) continue;
                add(level, x, bend, east, 0, used++);
            }
        }
        var summit = towers.arrival(8);
        if (summit != null) {
            // The library begins 24 blocks to the side. Its last sightline stays empty.
            int z = LayerJourney.district(seed, cx, cz, 8).z();
            approach(9, summit, z, false, 0);
        }
    }

    private int approach(int level, TowerNetwork.Tower tower, int bend, boolean outgoing, int used) {
        // This short leg already has an open wash court and a working tap. Keep both
        // banks available since the court can be on either side of the avenue.
        if (level == 8 && tower.x() == 0 && tower.z() == 0) return used;
        int length = Math.abs(tower.z() - bend);
        int sign = Integer.signum(tower.z() - bend);
        int count = 1 + (length - 128) / 128;
        for (int n = 0; n < count; n++) {
            int offset = count == 1 ? 48 : 60 + n * (length - 140) / (count - 1);
            int z = bend + sign * offset;
            // Passenger trains outside the home district extend beyond the usual frontage.
            if (level == 3 && (cx != 0 || cz != 0) && sign < 0 && offset < 116 &&
                    Math.abs(tower.x() - LayerJourney.district(seed, cx, cz, 2).x()) == 128) continue;
            add(level, tower.x(), z, 0, outgoing ? sign : -sign, used++);
        }
        return used;
    }

    private void add(int level, int x, int z, int dx, int dz, int order) {
        long key = hash(seed ^ (long) level * 0x5829, x, z);
        Kind kind;
        boolean home = cx == 0 && cz == 0;
        if (order == 0 && (home || (key & 6) != 0)) kind = Kind.WALK;
        else if (order == 1 && (home ? level % 3 != 1 : (key & 4) == 0)) kind = Kind.DIVERSION;
        else if (order == 2 && (home || (key & 8) != 0) || order == 1 && level == 1) kind = Kind.RELAY;
        else {
            // Rotate the quieter stretches; a collapse is exceptional, not a road texture.
            int beat = Math.floorMod(hash(seed, cx + level, cz) + order, 5);
            kind = switch (beat) {
                case 0 -> Kind.MUSIC;
                case 1, 3 -> Kind.WINDOW;
                default -> Kind.SILENCE;
            };
        }
        // Both the open side and the breaks in the street persist across chunk boundaries.
        int side = (key & 1) == 0 ? -1 : 1;
        Span span = new Span(level, kind, x, z, dx, dz, side, key);
        spans.add(span);
        int rx = dx == 0 ? 23 : 39, rz = dz == 0 ? 23 : 39;
        for (int i = cell(x - cx - rx); i <= cell(x - cx + rx); i++) {
            for (int j = cell(z - cz - rz); j <= cell(z - cz + rz); j++) {
                int square = i + SIDE * j;
                squares[square] = new Entry(span, squares[square]);
            }
        }
    }

    static Roadside at(long seed, int x, int z) {
        int cx = x - local(x), cz = z - local(z);
        Roadside plan = LAST.get();
        if (plan == null || plan.seed != seed || plan.cx != cx || plan.cz != cz) {
            plan = new Roadside(seed, cx, cz);
            LAST.set(plan);
        }
        return plan;
    }

    List<Span> spans() { return List.copyOf(spans); }

    private static int cell(int local) { return (local + PERIOD / 2) >> 6; }

    static void column(long seed, int x, int z, Material[] out) {
        LayerJourney.column(seed, x, z, out);
        Roadside plan = at(seed, x, z);
        int square = cell(x - plan.cx) + SIDE * cell(z - plan.cz);
        for (Entry e = plan.squares[square]; e != null; e = e.next) e.span.draw(out, x, z);
    }
}
