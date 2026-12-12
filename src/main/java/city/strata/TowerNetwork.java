package city.strata;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static city.strata.PlateCity.*;

/** A district is planned before any of its chunks. Link i ends on deck i (zero based). */
final class TowerNetwork {
    private static final ThreadLocal<TowerNetwork> LAST = new ThreadLocal<>();
    static final int PITCH = 256;

    record Tower(int x, int z, int upper, TransferTower.Kind kind) {
        int bottom() { return upper == 0 ? 8 : deck(upper - 1); }
        int top() { return deck(upper); }
        int distance(int px, int pz) {
            int dx = Math.abs(px - x), dz = Math.abs(pz - z);
            return Math.max(dx, dz) + Math.min(dx, dz) / 3;
        }
    }

    private final long seed;
    private final int cx, cz;
    private final Tower[] links = new Tower[LEVELS];
    private final Avenue[] streets = new Avenue[LEVELS];

    static TowerNetwork at(long seed, int x, int z) {
        int cx = x - local(x), cz = z - local(z);
        TowerNetwork plan = LAST.get();
        if (plan == null || plan.seed != seed || plan.cx != cx || plan.cz != cz) {
            plan = new TowerNetwork(seed, cx, cz);
            LAST.set(plan);
        }
        return plan;
    }

    private TowerNetwork(long seed, int cx, int cz) {
        this.seed = seed;
        this.cx = cx;
        this.cz = cz;
        Random random = new Random(City.hash(seed ^ 0x327da52L, cx, cz));
        boolean home = cx == 0 && cz == 0;
        List<Footing> sites = new ArrayList<>();
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                // Keep clear of the stepped light well and reserve the home arrival.
                if (dz > 0 && Math.abs(dx) < 2 || home && dx == 0 && dz == 0) continue;
                sites.add(new Footing(cx + dx * PITCH, cz + dz * PITCH));
            }
        }
        Collections.shuffle(sites, random);
        // Take the highest, most constrained sites first. Each footing is used at most once.
        for (int upper = LEVELS - 1; upper >= 0; upper--) {
            if (home && upper == 7) {
                links[upper] = new Tower(0, 0, upper, TransferTower.Kind.FREIGHT);
                continue;
            }
            Tower next = departure(upper);
            for (int i = 0; i < sites.size(); i++) {
                Footing site = sites.get(i);
                if (!site.fits(upper) || next != null && site.x == next.x) continue;
                if (home && upper == 8 && (site.x == 0 || site.z < -PITCH || site.z > 0)) continue;
                boolean spiral = home && upper == 8 || upper > 0 && random.nextBoolean();
                links[upper] = new Tower(site.x, site.z, upper,
                    spiral ? TransferTower.Kind.SPIRAL : TransferTower.Kind.FREIGHT);
                sites.remove(i);
                break;
            }
        }
        for (int level = 0; level < LEVELS - 1; level++) {
            if (links[level] != null && links[level + 1] != null)
                streets[level] = new Avenue(links[level], links[level + 1]);
        }
    }

    private record Footing(int x, int z) {
        boolean fits(int level) {
            // Bound axis drift (420), edge wear (78) and the entire station apron.
            int width = ContinentalCity.REGION;
            int axisDistance = Math.abs(Math.floorMod(z + width / 2, width) - width / 2);
            return axisDistance + 420 + 78 + 160 <= ContinentalCity.halfWidth(level);
        }
    }

    Tower arrival(int level) { return links[level]; }
    Tower departure(int level) { return level + 1 < LEVELS ? links[level + 1] : null; }
    Avenue street(int level) { return streets[level]; }

    void draw(Material[] out, int x, int z) {
        int dx = Math.floorMod(x + PITCH / 2, PITCH) - PITCH / 2;
        int dz = Math.floorMod(z + PITCH / 2, PITCH) - PITCH / 2;
        if (dx >= -79 && dx <= 20 && Math.abs(dz) <= 36) {
            Tower tower = atFooting(x - dx, z - dz);
            if (tower != null) TransferTower.span(out, dx, dz, tower);
        }
        for (int level = 0; level < LEVELS - 1; level++) {
            if (streets[level] != null) streets[level].draw(out, x, z, deck(level));
        }
    }

    Tower atFooting(int x, int z) {
        for (Tower link : links) {
            if (link != null && link.x == x && link.z == z) return link;
        }
        return null;
    }

    Tower closest(int level, int x, int z) {
        Tower a = arrival(level), b = departure(level);
        if (a == null) return b;
        return b != null && b.distance(x, z) < a.distance(x, z) ? b : a;
    }

    District district(int level, int x, int z) {
        Tower tower = closest(level, x, z);
        if (tower == null) return District.SNOWFIELD;
        int dx = x - tower.x, dz = z - tower.z;
        long sector = City.hash(seed + level, tower.x, tower.z);
        int industrial = (sector & 1) == 0 ? dx : -dx;
        int edge = 103 + (8 - level) * 10 + (int) (sector >>> 4 & 31);
        int distance = tower.distance(x, z);
        if (industrial > 29 && industrial > Math.abs(dz) / 2 && distance < edge + 54)
            return District.WORKS;
        return distance < edge + (dz > 0 ? 18 : 0) ? District.HOUSING : District.SNOWFIELD;
    }
}
