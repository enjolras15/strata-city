package city.strata;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.GlassBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.TropicalFishEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.tick.OrderedTick;
import static city.strata.Material.*;

/** The public face of the old utility works. A batch belongs to the machinery,
 * so a second traveller can finish it and leaving the district never erases it. */
public class WorksBlock extends Block {
    static final EnumMap<Material, WorksBlock> BLOCKS = new EnumMap<>(Material.class);
    private static final IntProperty PHASE = IntProperty.of("phase", 0, 4);
    private static final Block WINDOW = new GlassBlock(Settings.copy(Blocks.GLASS)) {
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            builder.add(Properties.BLOCK_HALF);
        }
    };

    static BlockState window(boolean upper) {
        return WINDOW.getDefaultState().with(Properties.BLOCK_HALF, upper ? BlockHalf.TOP : BlockHalf.BOTTOM);
    }

    private static final class RainBowl extends WorksBlock {
        RainBowl(Material key) { super(key); }
        @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
            super.appendProperties(builder);
            builder.add(Properties.TRIGGERED);
        }
    }
    private final Material kind;

    public static void register() {
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "tank_window"), WINDOW);
        for (Material key : new Material[]{DRIP_TIN, DRIP_WOOD, DRIP_STONE, FLOUR_BIN,
                KNEADING_TABLE, RATION_OVEN, LIFE_PUMP, FEED_CHUTE}) {
            WorksBlock block = switch (key) {
                case DRIP_TIN, DRIP_STONE, DRIP_WOOD -> new RainBowl(key);
                default -> new WorksBlock(key);
            };
            BLOCKS.put(key, block);
            Registry.register(Registries.BLOCK, new Identifier("stratacity", key.name().toLowerCase(Locale.ROOT)), block);
        }
    }

    private WorksBlock(Material kind) {
        super(Settings.copy(Blocks.CUT_COPPER).nonOpaque().luminance(state -> switch (kind) {
            case LIFE_PUMP -> 14;
            case RATION_OVEN -> state.get(PHASE) == 0 ? 3 : 14;
            case KNEADING_TABLE -> state.get(PHASE) == 0 ? 2 : 11;
            case FEED_CHUTE, FLOUR_BIN -> 8;
            default -> 0;
        }));
        this.kind = kind;
        setDefaultState(getDefaultState().with(PHASE, 0));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(PHASE);
    }

    private boolean resonator() {
        return kind == DRIP_TIN || kind == DRIP_WOOD || kind == DRIP_STONE;
    }

    // Protochunks don't call onBlockAdded. Only the four live points need clocks.
    void start(Chunk chunk, BlockPos pos) {
        if (resonator() || kind == LIFE_PUMP)
            chunk.getBlockTickScheduler().scheduleTick(OrderedTick.create(this, pos.toImmutable()));
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                         Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        ServerWorld server = (ServerWorld) world;
        int phase = state.get(PHASE);
        if (resonator()) {
            int next = (phase + 1) % 5;
            change(server, pos, state, next);
            ring(server, pos, next, true);
        } else if (kind == FEED_CHUTE) {
            feed(server, pos, player, hand, state);
        } else if (kind != LIFE_PUMP) {
            MillLine.use(server, pos, player, kind, state, phase);
        }
        return ActionResult.CONSUME;
    }

    private static void change(ServerWorld world, BlockPos pos, BlockState state, int phase) {
        world.setBlockState(pos, state.with(PHASE, phase), Block.NOTIFY_ALL);
    }

    private static void sound(ServerWorld w, BlockPos p, SoundEvent sound, float volume, float pitch) {
        w.playSound(null, p, sound, SoundCategory.BLOCKS, volume, pitch);
    }

    private void ring(ServerWorld w, BlockPos pos, int phase, boolean tap) {
        int step = switch (phase) { case 1 -> 2; case 2 -> 4; case 3 -> 7; case 4 -> 9; default -> 0; };
        SoundEvent voice = switch (kind) {
            case DRIP_TIN -> SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value();
            case DRIP_WOOD -> SoundEvents.BLOCK_NOTE_BLOCK_XYLOPHONE.value();
            default -> SoundEvents.BLOCK_NOTE_BLOCK_HARP.value();
        };
        sound(w, pos, voice, tap ? .72F : .42F, (float) Math.pow(2, (step - 5) / 12.0));
        w.spawnParticles(ParticleTypes.SPLASH, pos.getX()+.5, pos.getY()+1.06, pos.getZ()+.5, 5, .12, .03, .12, .03);
        if (tap) w.spawnParticles(ParticleTypes.NOTE, pos.getX()+.5, pos.getY()+1.4, pos.getZ()+.5, 0, step/24.0, 0, 0, 1);
    }

    @Override public void scheduledTick(BlockState state, ServerWorld w, BlockPos pos, Random random) {
        int phase = state.get(PHASE);
        if (resonator()) {
            // Give the drop time to fall from its gutter before the surface sounds.
            boolean falling = state.get(Properties.TRIGGERED);
            if (w.isAir(pos.up(6)) || !w.isAir(pos.up())) {
                if (falling) w.setBlockState(pos, state.with(Properties.TRIGGERED, false), Block.NOTIFY_LISTENERS);
                w.scheduleBlockTick(pos, this, 80);
                return;
            }
            w.setBlockState(pos, state.with(Properties.TRIGGERED, !falling), Block.NOTIFY_LISTENERS);
            if (!falling) {
                w.spawnParticles(ParticleTypes.FALLING_WATER, pos.getX()+.5, pos.getY()+5.92, pos.getZ()+.5, 1, 0, 0, 0, 0);
                w.scheduleBlockTick(pos, this, 13);
            } else {
                ring(w, pos, phase, false);
                int beat = kind == DRIP_TIN ? 17 : kind == DRIP_WOOD ? 25 : 34;
                w.scheduleBlockTick(pos, this, (w.isRaining() ? beat : 2 * beat) - 13 + random.nextInt(4));
            }
        } else if (kind == LIFE_PUMP) {
            if (!w.getBlockState(pos.up()).isOf(Blocks.WATER)) return;
            if (phase == 0) {
                // Commission the nursery exactly once, even when the animal is later removed.
                var fish = EntityType.TROPICAL_FISH.create(w);
                if (fish != null) {
                    var markings = new TropicalFishEntity.Variant(TropicalFishEntity.Variety.FLOPPER,
                            DyeColor.ORANGE, DyeColor.WHITE);
                    NbtCompound data = new NbtCompound();
                    fish.writeCustomDataToNbt(data);
                    data.putInt("Variant", markings.getId());
                    fish.readCustomDataFromNbt(data);
                    fish.setPersistent();
                    fish.refreshPositionAndAngles(pos.getX()+.5, pos.getY()+1.75, pos.getZ()+.5, 0, 0);
                    if (w.spawnEntity(fish)) change(w, pos, state, 1);
                }
            }
            w.spawnParticles(ParticleTypes.BUBBLE, pos.getX()+.5, pos.getY()+1.2, pos.getZ()+.5, 6, .25, .06, .25, .03);
            sound(w, pos, SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, 1.8F, .67F);
            w.scheduleBlockTick(pos, this, 34 + random.nextInt(10));
        } else if (kind == FEED_CHUTE) {
            change(w, pos, state, 0);
        } else if (kind == RATION_OVEN && (phase == 1 || phase == 2)) {
            change(w, pos, state, phase + 2);
            sound(w, pos, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), .5F, 1.25F);
            w.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX()+.5, pos.getY()+1.1,
                    pos.getZ()+.5, 4, .1, .03, .1, .025);
        }
    }

    private static void feed(ServerWorld w, BlockPos pos, PlayerEntity player, Hand hand, BlockState state) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(Expedition.RATION)) {
            player.sendMessage(Text.translatable(Expedition.RATION.getTranslationKey()).append("  →  ><>"), true);
            return;
        }
        if (state.get(PHASE) != 0) return;
        var tank = new Box(pos.east()).expand(0, 0, 3).stretch(6, 1, 0);
        var swimmers = w.getEntitiesByClass(TropicalFishEntity.class, tank, fish -> fish.isAlive());
        if (swimmers.isEmpty()) return;
        var fish = swimmers.get(0);
        if (!player.isCreative()) stack.decrement(1);
        fish.getNavigation().startMovingTo(pos.getX()+1.7, pos.getY()+.15, pos.getZ()+.5, 1.4);
        w.spawnParticles(ParticleTypes.HEART, fish.getX(), fish.getY()+.25, fish.getZ(), 5, .2, .08, .2, .02);
        sound(w, pos, SoundEvents.ENTITY_GENERIC_EAT, .65F, 1.4F);
        change(w, pos, state, 1);
        w.scheduleBlockTick(pos, state.getBlock(), 80);
    }

    private static final class MillLine {
        // Table: empty, flour, slab, ring. Oven: idle, baking (1/2), ready (3/4).
        static void use(ServerWorld w, BlockPos pos, PlayerEntity p, Material kind, BlockState state, int phase) {
            BlockPos bench = switch (kind) {
                case FLOUR_BIN -> pos.west(8);
                case RATION_OVEN -> pos.east(8);
                default -> pos;
            };
            if (kind == RATION_OVEN && phase >= 3) {
                change(w, pos, state, 0);
                ItemStack food = new ItemStack(Expedition.RATION, 2);
                if (phase == 4) food.getOrCreateNbt().putInt("CustomModelData", 1401);
                p.getInventory().offerOrDrop(food);
                sound(w, pos, SoundEvents.ENTITY_ITEM_PICKUP, .6F, .9F);
                p.sendMessage(Text.translatable(Expedition.RATION.getTranslationKey()).append(" × 2"), true);
                return;
            }
            BlockState table = w.getBlockState(bench);
            if (!table.isOf(BLOCKS.get(KNEADING_TABLE))) {
                sound(w, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, .6F, .55F);
                return;
            }
            int step = table.get(PHASE);
            if (kind == FLOUR_BIN && step == 0) {
                change(w, bench, table, 1);
                sound(w, pos, SoundEvents.BLOCK_SAND_PLACE, .95F, .75F);
                w.spawnParticles(ParticleTypes.CLOUD, bench.getX()+.5, bench.getY()+1.2, bench.getZ()+.5,
                        15, .35, .2, .24, .01);
                step = 1;
            } else if (kind == KNEADING_TABLE && step > 0) {
                step = step == 2 ? 3 : 2;
                change(w, bench, table, step);
                sound(w, pos, SoundEvents.BLOCK_SLIME_BLOCK_PLACE, .68F, 1.2F);
            } else if (kind == RATION_OVEN) {
                if (phase > 0) {
                    p.sendMessage(Text.literal("• • •"), true);
                    return;
                }
                if (step >= 2) {
                    change(w, bench, table, 0);
                    change(w, pos, state, step - 1);
                    w.scheduleBlockTick(pos, state.getBlock(), 80);
                    sound(w, pos, SoundEvents.BLOCK_FIRE_EXTINGUISH, .55F, 1.5F);
                    p.sendMessage(Text.literal("≈  4  ≈"), true);
                    return;
                }
            }
            String line = switch (step) {
                case 0 -> "[1]  →   2   →   3";
                case 1 -> " 1   →  [2]  →   3";
                case 2 -> " 1   →   ■   →  [3]";
                default -> " 1   →   ○   →  [3]";
            };
            p.sendMessage(Text.literal(line), true);
        }
    }
}
