package city.strata;

import java.util.Locale;
import java.util.List;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import static city.strata.DistantJourney.*;

/** Each receiver carries its recordings. All routing is arithmetic on the server's layout
 * seed. Looking for a signal never loads a remote chunk or asks a client to know the seed. */
final class SignalReceiver extends Item {
    static final Item ITEM = new SignalReceiver();
    private static final String KNOWN = "Recordings", START = "PlayFrom", TRACK = "Track";
    private static final int[][] NOTES = {
        {6, 13, 15, 18}, {17, 13, 10, 8}, {6, 10, 13, 20},
        {18, 15, 13, 10}, {8, 13, 10, 8}, {6, 1, 8, 6}
    };

    private SignalReceiver() { super(new Settings().maxCount(1)); }

    static ItemStack obtain(PlayerEntity player, Hand hand) {
        if (player.getStackInHand(hand).isOf(ITEM)) return player.getStackInHand(hand);
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            ItemStack stack = inventory.getStack(i);
            if (stack.isOf(ITEM)) return stack;
        }
        int slot = inventory.getEmptySlot();
        if (slot < 0) return ItemStack.EMPTY;
        var stack = new ItemStack(ITEM);
        inventory.setStack(slot, stack);
        return stack;
    }

    static int recordings(ItemStack stack) {
        return stack.hasNbt() ? stack.getNbt().getInt(KNOWN) & COMPLETE : 0;
    }

    private static String key(Station station) { return station.name().toLowerCase(Locale.ROOT); }

    static void record(World world, PlayerEntity player, ItemStack stack, Station station) {
        int known = recordings(stack);
        if (station == null) {
            player.sendMessage(Text.translatable("message.stratacity.depart").formatted(Formatting.GOLD), false);
        } else {
            known |= station.bit();
            stack.getOrCreateNbt().putInt(KNOWN, known);
            player.sendMessage(Text.translatable("message.stratacity.memory_" + key(station))
                    .formatted(Formatting.AQUA), false);
        }
        if (known == COMPLETE) player.sendMessage(Text.translatable("message.stratacity.song")
                .formatted(Formatting.GOLD), false);
        play(world, stack, station == null || known == COMPLETE ? -1 : station.ordinal());
        guide((ServerWorld) world, player, known);
    }

    private static void guide(ServerWorld world, PlayerEntity player, int known) {
        var chunks = world.getChunkManager();
        if (!(chunks.getChunkGenerator() instanceof CityChunkGenerator city) || !city.hasJourney()) return;
        int x = player.getBlockX(), z = player.getBlockZ();
        int from = project(x, z);
        Stop target = at(CityChunkGenerator.layoutSeed(chunks.getNoiseConfig())).next(from, known);
        Text hint;
        if (target == null) {
            hint = Text.translatable("message.stratacity.whole");
        } else if (Math.abs(x) <= 24 && z >= 156 && z < Z - 12) {
            hint = Text.translatable("message.stratacity.south", Z - z);
        } else if (Math.abs(x - target.x()) <= 121 && Math.abs(z - target.z()) <= 72) {
            hint = Text.translatable("message.stratacity.find_" + key(target.station()), target.x());
        } else {
            int distance = delta(from, target.metre());
            int ahead = Math.floorMod(from + Integer.signum(distance) * 3, LENGTH);
            String direction = ahead < X || ahead >= LENGTH - X ? (distance > 0 ? "east" : "west")
                    : ahead < X + 2 * Z ? (distance > 0 ? "north" : "south")
                    : ahead < LENGTH - X - 2 * Z ? (distance > 0 ? "west" : "east")
                    : (distance > 0 ? "south" : "north");
            hint = Text.translatable("message.stratacity.tune",
                    Text.translatable("message.stratacity.toward_" + direction),
                    Math.abs(distance), target.x(), target.z());
        }
        player.sendMessage(Text.literal("♫ " + Integer.bitCount(known) + "/6   ").formatted(Formatting.GOLD)
                .append(hint.copy().formatted(Formatting.WHITE)), true);
    }

    @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!world.isClient) {
            guide((ServerWorld) world, player, recordings(stack));
            play(world, stack, -1);
            player.getItemCooldownManager().set(this, 12);
        }
        return TypedActionResult.success(stack, world.isClient);
    }

    private static void play(World world, ItemStack stack, int track) {
        var tag = stack.getOrCreateNbt();
        tag.putLong(START, world.getTime() + 1);
        tag.putInt(TRACK, track);
    }

    @Override public void inventoryTick(ItemStack stack, World world, Entity owner, int slot, boolean selected) {
        if (!(world instanceof ServerWorld server)) return;
        if (selected && owner instanceof PlayerEntity player && world.getTime() % 35 == 0
                && Math.abs(player.getBlockY() - TOP) <= 18 && recordings(stack) != COMPLETE) {
            int x = Math.abs(player.getBlockX()), z = Math.abs(player.getBlockZ());
            if (x <= X + 75 && z <= Z + 75 && (x >= X - 75 || z >= Z - 75
                    || x <= 24 && player.getBlockZ() >= 156)) guide(server, player, recordings(stack));
        }
        if (!stack.hasNbt() || !stack.getNbt().contains(START)) return;
        var tag = stack.getNbt();
        long elapsed = world.getTime() - tag.getLong(START);
        int track = tag.getInt(TRACK);
        int known = recordings(stack);
        int parts = track < 0 ? Integer.bitCount(known) : 1;
        if (elapsed < -1 || elapsed >= Math.max(1, parts) * 28L) {
            tag.remove(START);
            tag.remove(TRACK);
            return;
        }
        if (elapsed < 0 || elapsed % 28 >= 24 || elapsed % 28 % 6 != 0) return;
        int beat = (int) (elapsed % 28) / 6;
        if (track < 0) {
            for (int i = 0; i < elapsed / 28; i++) known &= known - 1;
            track = Integer.numberOfTrailingZeros(known);
        }
        if (track >= NOTES.length && beat > 0) return;
        int note = track < NOTES.length ? NOTES[track][beat] : 13;
        world.playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.BLOCK_NOTE_BLOCK_HARP.value(),
                SoundCategory.RECORDS, 0.85F, (float) Math.pow(2, (note - 12) / 12.0));
        if (parts == NOTES.length && beat == 0) world.playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), SoundCategory.RECORDS, 0.32F, 0.5F);
    }

    @Override public void appendTooltip(ItemStack stack, World world, List<Text> lines, TooltipContext ctx) {
        lines.add(Text.translatable("message.stratacity.dial").formatted(Formatting.GRAY));
        for (Station station : Station.values()) {
            if ((recordings(stack) & station.bit()) != 0)
                lines.add(Text.translatable("block.stratacity.signal_" + key(station)).formatted(Formatting.AQUA));
        }
    }
}
