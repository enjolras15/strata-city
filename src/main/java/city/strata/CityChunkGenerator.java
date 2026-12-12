package city.strata;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.structure.StructureSet;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import net.minecraft.world.gen.noise.NoiseConfig;

public final class CityChunkGenerator extends ChunkGenerator {
    private static final int BOTTOM = -64;

    // The codec ID is saved in level.dat. Bind each ID to its original sampler and height.
    public enum Layout {
        LEGACY("strata", 384, city.strata.legacy.City::column),
        TERRACES("terraces", 640, city.strata.terraces.City::column),
        DEEP_CITY("deep_city", 1600, City::column),
        DRAWER_COURT("drawer_court", 1600, (seed, x, z, out) -> City.column(seed, x, z, out, true, true)),
        DRAWER_COURT_INTACT("drawer_court_intact", 1600, (seed, x, z, out) -> City.column(seed, x, z, out, true, false)),
        DRAWER_COURT_PLAIN("drawer_court_plain", 1600, (seed, x, z, out) -> City.column(seed, x, z, out, false, true)),
        TOWER_DISTRICTS("tower_districts", 1600, PlateCity::column),
        CONTINENTAL("continental", 1600, ContinentalCity::column),
        OLD_QUARTERS("old_quarters", 1600, (seed, x, z, out) -> PlateCity.column(seed, x, z, out, PlateCity.Plan.OLD_QUARTERS)),
        STAGGERED("staggered_towers", 1600, (seed, x, z, out) -> PlateCity.column(seed, x, z, out, PlateCity.Plan.STAGGERED)),
        SNOWMELT("snowmelt", 1600, Snowmelt::column),
        DISTANT("distant_stations", 1600, DistantJourney::column),
        NINE_LAYERS("nine_layers", 1600, LayerJourney::column),
        ROADSIDE("roadside", 1600, Roadside::column);

        public final Identifier id;
        public final Codec<CityChunkGenerator> codec;
        private final int height;
        private final ColumnSampler sampler;

        Layout(String path, int height, ColumnSampler sampler) {
            this.id = new Identifier("stratacity", path);
            this.height = height;
            this.sampler = sampler;
            this.codec = BiomeSource.CODEC.fieldOf("biome_source")
                .xmap(source -> new CityChunkGenerator(source, this), ChunkGenerator::getBiomeSource).codec();
        }
    }

    @FunctionalInterface
    private interface ColumnSampler {
        void sample(long seed, int x, int z, Material[] column);
    }

    private static final class Palette {
        static final BlockState[] STATES = createPalette();
    }

    private final Layout layout;

    private CityChunkGenerator(BiomeSource biomeSource, Layout layout) {
        super((layout == Layout.STAGGERED || layout == Layout.SNOWMELT || layout == Layout.DISTANT
                || layout == Layout.NINE_LAYERS || layout == Layout.ROADSIDE) && biomeSource instanceof DistrictBiomeSource districts
            ? districts.forNewWorld() : biomeSource);
        this.layout = layout;
    }

    public static boolean hasCityAtmosphere(Identifier dimensionType) {
        return Layout.TERRACES.id.equals(dimensionType) || Layout.DEEP_CITY.id.equals(dimensionType);
    }

    public boolean usesTowerDistricts() {
        return layout == Layout.TOWER_DISTRICTS || usesContinentalPlates();
    }

    public boolean usesContinentalPlates() {
        return layout == Layout.CONTINENTAL || usesOldQuarters();
    }

    boolean usesOldQuarters() {
        return layout == Layout.OLD_QUARTERS || hasStaggeredTowers();
    }

    boolean hasStaggeredTowers() {
        return layout == Layout.STAGGERED || hasSnowmelt();
    }

    public boolean hasSnowmelt() {
        return layout == Layout.SNOWMELT || layout == Layout.DISTANT || hasLayers();
    }

    public boolean hasLayers() {
        return layout == Layout.NINE_LAYERS || layout == Layout.ROADSIDE;
    }

    @Override public StructurePlacementCalculator createStructurePlacementCalculator(
            RegistryWrapper<StructureSet> structureSets, NoiseConfig config, long seed) {
        // The game supplies the world seed here, before either biome sampling or structure placement.
        if (hasStaggeredTowers() && biomeSource instanceof DistrictBiomeSource districts)
            districts.useTowerNetwork(layoutSeed(config));
        return super.createStructurePlacementCalculator(structureSets, config, seed);
    }

    private static BlockState[] createPalette() {
        Material[] materials = Material.values();
        BlockState[] states = new BlockState[materials.length];
        for (Material material : materials) {
            if (material == Material.VIEW_LOWER || material == Material.VIEW_UPPER) {
                states[material.ordinal()] = WorksBlock.window(material == Material.VIEW_UPPER);
            } else if (RoadHardware.BLOCKS.containsKey(material)) {
                states[material.ordinal()] = RoadHardware.BLOCKS.get(material).getDefaultState();
            } else if (WorksBlock.BLOCKS.containsKey(material)) {
                states[material.ordinal()] = WorksBlock.BLOCKS.get(material).getDefaultState();
            } else if (material == Material.DRAWER_CLOSED || material == Material.DRAWER_OPENABLE) {
                states[material.ordinal()] = DrawerBlocks.PANEL.getDefaultState()
                    .with(DrawerPanelBlock.MOVABLE, material == Material.DRAWER_OPENABLE);
            } else if (material.name().startsWith("WAY_")) {
                Direction arrow = Direction.valueOf(material.name().substring(4));
                states[material.ordinal()] = WaymarkBlock.PLATE.getDefaultState().with(WaymarkBlock.FACING, arrow);
            } else if (material == Material.REST_SEAT) {
                states[material.ordinal()] = RestSeatBlock.CHAIR.getDefaultState();
            } else if (material == Material.FREIGHT_UP || material == Material.FREIGHT_DOWN) {
                states[material.ordinal()] = (material == Material.FREIGHT_UP ? LiftControlBlock.UP : LiftControlBlock.DOWN)
                    .getDefaultState().with(LiftControlBlock.FREIGHT, true);
            } else if (material == Material.LIFT_UP || material == Material.LIFT_DOWN) {
                states[material.ordinal()] = (material == Material.LIFT_UP ? LiftControlBlock.UP : LiftControlBlock.DOWN).getDefaultState();
            } else if (material == Material.LADDER_NORTH) {
                states[material.ordinal()] = Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.NORTH);
            } else if (material == Material.STONE_BRICK_STAIRS_NORTH) {
                states[material.ordinal()] = Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH);
            } else if (material == Material.RAIL_EAST) {
                states[material.ordinal()] = Blocks.RAIL.getDefaultState().with(net.minecraft.block.RailBlock.SHAPE,
                        net.minecraft.block.enums.RailShape.EAST_WEST);
            } else if (material == Material.LADDER_SOUTH) {
                states[material.ordinal()] = Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.SOUTH);
            } else if (material == Material.FALLING_WATER) {
                states[material.ordinal()] = Blocks.WATER.getDefaultState().with(FluidBlock.LEVEL, 8);
            } else if (material == Material.STONE_BRICK_STAIRS_SOUTH) {
                states[material.ordinal()] = Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH);
            } else {
                Identifier name = new Identifier("minecraft", material.name().toLowerCase(Locale.ROOT));
                states[material.ordinal()] = Registries.BLOCK.getOrEmpty(name).orElseThrow(
                    () -> new IllegalStateException("Unknown city block: " + name)).getDefaultState();
            }
        }
        return states;
    }

    static long layoutSeed(NoiseConfig config) {
        return config.getOrCreateRandomDeriver(Layout.LEGACY.id).split(0, 0, 0).nextLong();
    }

    public BlockPos entrance(net.minecraft.server.world.ServerWorld world) {
        long seed = layoutSeed(world.getChunkManager().getNoiseConfig());
        var gate = LayerJourney.district(seed, 0, 0, 2);
        return new BlockPos(gate.x(), PlateCity.deck(2) + 1, gate.z() - 58);
    }

    private void sample(Material[] column, long seed, int x, int z) {
        Arrays.fill(column, Material.AIR);
        layout.sampler.sample(seed, x, z, column);
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Executor executor, Blender blender, NoiseConfig config,
                                                  StructureAccessor structures, Chunk chunk) {
        long seed = layoutSeed(config);
        return CompletableFuture.supplyAsync(() -> {
            Material[] column = new Material[layout.height];
            BlockPos.Mutable pos = new BlockPos.Mutable();
            Heightmap surface = chunk.getHeightmap(Heightmap.Type.WORLD_SURFACE_WG);
            Heightmap floor = chunk.getHeightmap(Heightmap.Type.OCEAN_FLOOR_WG);
            for (int z = 0; z < 16; z++) {
                int worldZ = chunk.getPos().getStartZ() + z;
                for (int x = 0; x < 16; x++) {
                    int worldX = chunk.getPos().getStartX() + x;
                    sample(column, seed, worldX, worldZ);
                    // Each heightmap only needs its highest matching block.
                    boolean foundSurface = false;
                    boolean foundFloor = false;
                    for (int i = layout.height - 1; i >= 0; i--) {
                        if (column[i] == Material.AIR) continue;
                        int y = BOTTOM + i;
                        BlockState state = Palette.STATES[column[i].ordinal()];
                        chunk.setBlockState(pos.set(worldX, y, worldZ), state, false);
                        if (column[i] == Material.IRON_BARS) chunk.markBlockForPostProcessing(pos);
                        if (state.getBlock() instanceof WorksBlock device) device.start(chunk, pos);
                        if (!foundSurface) {
                            surface.trackUpdate(x, y, z, state);
                            foundSurface = true;
                        }
                        if (!foundFloor && Heightmap.Type.OCEAN_FLOOR_WG.getBlockPredicate().test(state)) {
                            floor.trackUpdate(x, y, z, state);
                            foundFloor = true;
                        }
                    }
                }
            }
            return chunk;
        }, executor);
    }

    @Override
    public int getHeight(int x, int z, Heightmap.Type type, HeightLimitView world, NoiseConfig config) {
        Material[] column = new Material[layout.height];
        sample(column, layoutSeed(config), x, z);
        for (int y = Math.min(BOTTOM + layout.height, world.getTopY()) - 1; y >= Math.max(BOTTOM, world.getBottomY()); y--) {
            if (type.getBlockPredicate().test(Palette.STATES[column[y - BOTTOM].ordinal()])) return y + 1;
        }
        return world.getBottomY();
    }

    @Override
    public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView world, NoiseConfig config) {
        Material[] column = new Material[layout.height];
        sample(column, layoutSeed(config), x, z);
        BlockState[] states = new BlockState[layout.height];
        for (int i = 0; i < layout.height; i++) states[i] = Palette.STATES[column[i].ordinal()];
        return new VerticalBlockSample(BOTTOM, states);
    }

    @Override protected Codec<? extends ChunkGenerator> getCodec() { return layout.codec; }
    @Override public int getMinimumY() { return BOTTOM; }
    @Override public int getWorldHeight() { return layout.height; }
    @Override public int getSeaLevel() { return 2; }

    // The city layout supplies its own surface, structures and decoration.
    @Override public void buildSurface(ChunkRegion region, StructureAccessor structures, NoiseConfig config, Chunk chunk) {}
    @Override public void carve(ChunkRegion region, long seed, NoiseConfig config, BiomeAccess biomes,
                                StructureAccessor structures, Chunk chunk, GenerationStep.Carver step) {}
    @Override public void generateFeatures(StructureWorldAccess world, Chunk chunk, StructureAccessor structures) {
        if (usesTowerDistricts()) super.generateFeatures(world, chunk, structures);
    }
    @Override public void setStructureStarts(DynamicRegistryManager registries, StructurePlacementCalculator placement,
                                             StructureAccessor structures, Chunk chunk, StructureTemplateManager templates) {
        if (usesTowerDistricts()) super.setStructureStarts(registries, placement, structures, chunk, templates);
    }
    @Override public void populateEntities(ChunkRegion region) {
        // This is the initial population pass only. Driving away or packing the
        // vehicle must leave an empty parking bay on subsequent chunk loads.
        if (hasLayers()) {
            var start = entrance(region.toServerWorld());
            int x = start.getX() + 5, z = start.getZ() + 16;
            if (region.getCenterPos().x == (x >> 4) && region.getCenterPos().z == (z >> 4)) {
                var vehicle = new KettenkradEntity(Expedition.TRACK_TYPE, region.toServerWorld());
                vehicle.refreshPositionAndAngles(x + .5, start.getY(), z + .5, 0, 0);
                region.spawnEntity(vehicle);
            }
            return;
        }
        if (!hasSnowmelt() || region.getCenterPos().x != 0 || region.getCenterPos().z != 15) return;
        var bike = new KettenkradEntity(Expedition.TRACK_TYPE, region.toServerWorld());
        bike.refreshPositionAndAngles(8.5, PlateCity.deck(7) + 1.0, Snowmelt.SHELTER - 5.5, 116, 0);
        region.spawnEntity(bike);
    }
    @Override public void getDebugHudText(List<String> lines, NoiseConfig config, BlockPos pos) {}
}
