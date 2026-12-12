package city.strata;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** An enamel destination plate set into the pavement. Its directions follow this world's tower plan. */
public final class WaymarkBlock extends Block {
    static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
    public static final WaymarkBlock PLATE = new WaymarkBlock();

    private WaymarkBlock() {
        super(Settings.copy(Blocks.CUT_COPPER).luminance(state -> 12));
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                       Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        var chunks = ((ServerWorld) world).getChunkManager();
        if (!(chunks.getChunkGenerator() instanceof CityChunkGenerator city) || !city.hasStaggeredTowers())
            return ActionResult.PASS;
        int level = Math.floorDiv(pos.getY() - PlateCity.deck(0), 160);
        if (level < 0 || level >= PlateCity.LEVELS) return ActionResult.PASS;
        long seed = CityChunkGenerator.layoutSeed(chunks.getNoiseConfig());
        TowerNetwork network = TowerNetwork.at(seed, pos.getX(), pos.getZ());
        TowerNetwork.Tower next = network.departure(level);
        if (city.hasLayers()) {
            var district = LayerJourney.district(seed, pos.getX(), pos.getZ(), level);
            // The home signs name the places served by this line. Outlying towers retain
            // their actual local coordinates, without promising a landmark in every bay.
            boolean home = Math.abs(pos.getX()) < 640 && Math.abs(pos.getZ()) < 640;
            if (district != null && home)
                player.sendMessage(Text.translatable("message.stratacity.street", level + 1,
                        name(level), district.x(), district.z()).formatted(Formatting.WHITE), false);
            route(player, next, level + 1, true, home);
            route(player, network.arrival(level), level - 1, false, home);
            return ActionResult.CONSUME;
        }
        if (next == null) return ActionResult.PASS;
        String key = next.kind() == TransferTower.Kind.SPIRAL
            ? "message.stratacity.way_spiral" : "message.stratacity.way_lift";
        player.sendMessage(Text.translatable(key, level + 1, level + 2, next.x(), next.z()), true);
        return ActionResult.CONSUME;
    }

    private static Text name(int level) {
        return Text.translatable("message.stratacity.layer_" + (level + 1));
    }

    private static void route(PlayerEntity player, TowerNetwork.Tower tower, int level, boolean up, boolean home) {
        if (tower == null) return;
        String kind = tower.kind() == TransferTower.Kind.SPIRAL ? "spiral" : "lift";
        var label = home ? name(level) : Text.literal("");
        player.sendMessage(Text.translatable("message.stratacity.line_" + kind,
                up ? "↑" : "↓", level + 1, label, tower.x(), tower.z())
                .formatted(up ? Formatting.GOLD : Formatting.AQUA), false);
    }
}
