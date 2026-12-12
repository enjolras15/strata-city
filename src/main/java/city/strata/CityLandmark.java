package city.strata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

/** Registered starts for the regional tower and the memorial wall on a suitable foundation. */
public final class CityLandmark extends Structure {
    private static final Codec<CityLandmark> CODEC = RecordCodecBuilder.create(i -> i.group(
        configCodecBuilder(i), Codec.BOOL.fieldOf("drawer_wall").forGetter(s -> s.wall)
    ).apply(i, CityLandmark::new));
    private static final StructureType<CityLandmark> TYPE = () -> CODEC;
    private static final StructurePieceType PIECE = (context, tag) -> new Fittings(tag);
    private final boolean wall;

    private CityLandmark(Config config, boolean wall) {
        super(config);
        this.wall = wall;
    }

    public static void register() {
        Identifier id = new Identifier("stratacity", "landmark");
        Registry.register(Registries.STRUCTURE_TYPE, id, TYPE);
        Registry.register(Registries.STRUCTURE_PIECE, id, PIECE);
    }

    @Override public StructureType<?> getType() { return TYPE; }

    @Override protected Optional<StructurePosition> getStructurePosition(Context context) {
        if (!(context.chunkGenerator() instanceof CityChunkGenerator city) || !city.usesTowerDistricts()) return Optional.empty();
        int x = context.chunkPos().getStartX(), z = context.chunkPos().getStartZ();
        long seed = CityChunkGenerator.layoutSeed(context.noiseConfig());
        if (!wall && city.hasStaggeredTowers()) {
            TowerNetwork.Tower link = TowerNetwork.at(seed, x, z).atFooting(x, z);
            if (link == null) return Optional.empty();
            int west = link.kind() == TransferTower.Kind.SPIRAL ? 79 : 9;
            BlockBox box = new BlockBox(x - west, link.bottom() - 1, z - 29, x + 20, link.top() + 16, z + 29);
            BlockPos entrance = new BlockPos(x, link.top() + 1, z + 16);
            return Optional.of(new StructurePosition(entrance, pieces -> pieces.addPiece(new Fittings(box, x, z, false, seed))));
        }
        if (PlateCity.local(x) != 0 || PlateCity.local(z) != 0) return Optional.empty();
        int summit = city.usesContinentalPlates() ? ContinentalCity.towerTop(seed, x, z) : 8;
        if (summit < (wall ? 6 : 0)) return Optional.empty();
        DrawerCourt court = wall ? City.wallSite(seed, x, z) : null;
        if (wall && court == null) return Optional.empty();
        int floor = PlateCity.deck(6) - 24;
        BlockBox box = wall ? new BlockBox(x + 4, floor - 4, z + 18, x + 84, floor + 14, z + court.lane() + 15)
            : new BlockBox(x - 17, 8, z - 17, x + 17, PlateCity.deck(summit) + 16, z + 17);
        BlockPos entrance = wall ? new BlockPos(x + 13, floor + 1, z + court.lane() + 2)
            : new BlockPos(x, PlateCity.deck(0) + 1, z + 16);
        return Optional.of(new StructurePosition(entrance, pieces -> pieces.addPiece(new Fittings(box, x, z, wall, seed))));
    }

    private static final class Fittings extends StructurePiece {
        private final int x, z;
        private final boolean wall;
        private final long seed;

        Fittings(BlockBox box, int x, int z, boolean wall, long seed) {
            super(PIECE, 0, box);
            this.x = x; this.z = z; this.wall = wall; this.seed = seed;
        }

        Fittings(NbtCompound nbt) {
            super(PIECE, nbt);
            x = nbt.getInt("AnchorX"); z = nbt.getInt("AnchorZ");
            wall = nbt.getBoolean("Wall"); seed = nbt.getLong("LayoutSeed");
        }

        @Override protected void writeNbt(StructureContext context, NbtCompound tag) {
            tag.putInt("AnchorX", x); tag.putInt("AnchorZ", z);
            tag.putBoolean("Wall", wall); tag.putLong("LayoutSeed", seed);
        }

        @Override public void generate(StructureWorldAccess world, StructureAccessor accessor, ChunkGenerator generator,
                Random random, BlockBox clip, ChunkPos chunk, BlockPos pivot) {
            if (!wall) {
                if (!(generator instanceof CityChunkGenerator city)) return;
                int summit;
                if (city.hasStaggeredTowers()) {
                    TowerNetwork.Tower link = TowerNetwork.at(seed, x, z).atFooting(x, z);
                    if (link == null) return;
                    summit = link.upper();
                    gate(world, clip, link.bottom());
                    gate(world, clip, link.top() - 24);
                    gate(world, clip, link.top());
                } else {
                    summit = city.usesContinentalPlates() ? ContinentalCity.towerTop(seed, x, z) : 8;
                    for (int i = 0; i <= summit; i++) {
                        lights(world, clip, PlateCity.deck(i) - 24);
                        lights(world, clip, PlateCity.deck(i));
                    }
                }
                int roof = PlateCity.deck(summit) + 9;
                if (city.usesContinentalPlates()) {
                    BlockPos store = new BlockPos(x + 5, PlateCity.deck(Math.min(7, summit)) + 1, z + 8);
                    addChest(world, clip, random, store, new Identifier("stratacity", "chests/transfer_depot"),
                            Blocks.CHEST.getDefaultState());
                }
                for (int y = roof + 1; y <= roof + 6; y++) place(world, clip, x + 5, y, z, Blocks.IRON_BARS.getDefaultState());
                place(world, clip, x + 5, roof + 7, z, Blocks.LIGHTNING_ROD.getDefaultState());
                return;
            }
            DrawerCourt court = City.wallSite(seed, x, z);
            if (court == null) return;
            int floor = PlateCity.deck(6) - 24;
            boolean memorial = generator instanceof CityChunkGenerator city && city.usesOldQuarters();
            int cupColumn = Math.min(court.lastPanelX(), 14 + (int) (City.hash(seed, x, z) & 3));
            for (int q : new int[]{3, 7}) {
                int wz = z + court.lane() + q;
                for (int u = 12; u <= court.lastPanelX() + 1; u++) {
                    int height = court.panelHeight(u, q);
                    if (height == 0) continue;
                    place(world, clip, x + u, floor, wz, Blocks.POLISHED_BASALT.getDefaultState());
                    for (int h = 1; h <= height; h++) {
                        boolean cup = memorial && q == 3 && h == 1 && u == cupColumn;
                        BlockState panel = DrawerBlocks.PANEL.getDefaultState()
                            .with(DrawerPanelBlock.MOVABLE, cup || u == 18 && q == 3 && h == 2)
                            .with(DrawerPanelBlock.KEEPSAKE, cup);
                        place(world, clip, x + u, floor + h, wz, panel);
                    }
                    place(world, clip, x + u, floor + height + 1, wz, Blocks.POLISHED_ANDESITE.getDefaultState());
                }
            }
        }

        private void gate(StructureWorldAccess world, BlockBox clip, int floor) {
            for (int side : new int[]{-4, 4}) {
                for (int y = 1; y <= 3; y++)
                    place(world, clip, x + side, floor + y, z + 16, Blocks.POLISHED_BASALT.getDefaultState());
                place(world, clip, x + side, floor + 4, z + 16, Blocks.SEA_LANTERN.getDefaultState());
                place(world, clip, x + side, floor + 5, z + 16, Blocks.EXPOSED_CUT_COPPER.getDefaultState());
            }
        }

        private void lights(StructureWorldAccess world, BlockBox clip, int floor) {
            place(world, clip, x - 3, floor + 4, z + 16, Blocks.SEA_LANTERN.getDefaultState());
            place(world, clip, x + 3, floor + 4, z + 16, Blocks.EXPOSED_CUT_COPPER.getDefaultState());
        }

        private static void place(StructureWorldAccess world, BlockBox clip, int x, int y, int z, BlockState state) {
            BlockPos pos = new BlockPos(x, y, z);
            if (clip.contains(pos)) world.setBlockState(pos, state, 2);
        }
    }
}
