package city.strata;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import static city.strata.Material.*;

/** Nothing ticks while the road is empty. A visitor briefly wakes up one local circuit. */
public final class RoadHardware {
    static final EnumMap<Material, Block> BLOCKS = new EnumMap<>(Material.class);
    private static final float[] NOTES = {.595f, .75f, .89f, 1, 1.12f, 1.5f, 1.12f, .89f};

    private RoadHardware() {}

    public static void register() {
        put(RIVET_PLATE, new Block(Block.Settings.copy(Blocks.IRON_BLOCK)));
        put(OXIDE_BEAM, new Block(Block.Settings.copy(Blocks.CUT_COPPER)));
        put(DRAIN_GRATE, new Block(Block.Settings.copy(Blocks.IRON_BLOCK).nonOpaque()));
        put(CAGED_LAMP, new Block(Block.Settings.copy(Blocks.REDSTONE_LAMP).luminance(state -> 13)));
        for (Material type : new Material[]{CHIME_PLATE, DYNAMO, RELAY_LAMP})
            put(type, new Pulse(type));
    }

    private static void put(Material type, Block block) {
        BLOCKS.put(type, Registry.register(Registries.BLOCK,
                new Identifier("stratacity", type.name().toLowerCase(Locale.ROOT)), block));
    }

    public static void registerItems() {
        for (Block block : BLOCKS.values()) Items.register(block);
    }

    public static Iterable<Block> fittings() {
        return java.util.Collections.unmodifiableCollection(BLOCKS.values());
    }

    private static final class Pulse extends Block {
        private final Material type;

        Pulse(Material type) {
            super(Settings.copy(Blocks.CUT_COPPER).luminance(state ->
                    state.get(Properties.LIT) ? 15 : type == DYNAMO ? 8 : type == CHIME_PLATE ? 3 : 0));
            this.type = type;
            setDefaultState(getDefaultState().with(Properties.LIT, false));
        }

        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Properties.LIT);
        }

        @Override public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
            if (type == CHIME_PLATE && world instanceof ServerWorld server &&
                    (entity instanceof PlayerEntity || entity instanceof KettenkradEntity))
                ring(server, pos, state);
            super.onSteppedOn(world, pos, state, entity);
        }

        private void ring(ServerWorld server, BlockPos pos, BlockState state) {
            if (state.get(Properties.LIT)) return;
            int note = Math.floorDiv(pos.getX() + pos.getZ(), 5);
            server.setBlockState(pos, state.with(Properties.LIT, true), Block.NOTIFY_LISTENERS);
            server.scheduleBlockTick(pos, this, 12);
            server.playSound(null, pos, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(),
                    SoundCategory.BLOCKS, .65f, NOTES[Math.floorMod(note, NOTES.length)]);
        }

        @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                            Hand hand, BlockHitResult hit) {
            if (type == RELAY_LAMP) return ActionResult.PASS;
            if (!(world instanceof ServerWorld server)) return ActionResult.SUCCESS;
            if (type == CHIME_PLATE) {
                ring(server, pos, state);
            } else if (!state.get(Properties.LIT)) {
                server.setBlockState(pos, state.with(Properties.LIT, true), Block.NOTIFY_LISTENERS);
                server.scheduleBlockTick(pos, this, 40);
                server.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN,
                        SoundCategory.BLOCKS, .85f, .65f);
                // One bank, from either end. A missing fitting interrupts the line.
                Block lamp = BLOCKS.get(RELAY_LAMP);
                for (Direction dir : Direction.Type.HORIZONTAL) {
                    for (int i = 0; i < 11; ++i) {
                        BlockPos next = pos.offset(dir, 4 + 6 * i);
                        if (!server.isChunkLoaded(next) || !server.getBlockState(next).isOf(lamp)) break;
                        server.scheduleBlockTick(next, lamp, 2 + 4 * i);
                    }
                }
            }
            return ActionResult.CONSUME;
        }

        @Override public void scheduledTick(BlockState state, ServerWorld server, BlockPos pos, Random random) {
            boolean light = type == RELAY_LAMP && !state.get(Properties.LIT);
            server.setBlockState(pos, state.with(Properties.LIT, light), Block.NOTIFY_LISTENERS);
            if (light) {
                server.scheduleBlockTick(pos, this, 1200);
                server.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, .42f, .8f);
            }
        }
    }
}
