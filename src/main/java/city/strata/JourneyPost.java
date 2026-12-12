package city.strata;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class JourneyPost extends Block {
    static final EnumMap<Material, JourneyPost> POSTS = new EnumMap<>(Material.class);
    private final DistantJourney.Station station;

    private JourneyPost(DistantJourney.Station station) {
        super(Settings.copy(Blocks.LODESTONE).strength(-1, 3600000).luminance(s -> 13));
        this.station = station;
    }

    public static void register() {
        POSTS.put(Material.SIGNAL_HOME, new JourneyPost(null));
        for (var station : DistantJourney.Station.values()) POSTS.put(station.signal, new JourneyPost(station));
        POSTS.forEach((key, post) -> Registry.register(Registries.BLOCK,
                new Identifier("stratacity", key.name().toLowerCase(Locale.ROOT)), post));
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                        Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        var chunks = ((ServerWorld) world).getChunkManager();
        if (!(chunks.getChunkGenerator() instanceof CityChunkGenerator city) || !city.hasJourney())
            return ActionResult.PASS;
        var receiver = SignalReceiver.obtain(player, hand);
        if (receiver.isEmpty()) player.sendMessage(Text.translatable("message.stratacity.full"), true);
        else SignalReceiver.record(world, player, receiver, station);
        return ActionResult.CONSUME;
    }
}
