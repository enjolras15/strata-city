package city.strata;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class LiftControlBlock extends Block {
    public static final LiftControlBlock UP = new LiftControlBlock(1), DOWN = new LiftControlBlock(-1);
    private final int direction;

    private LiftControlBlock(int direction) {
        super(Settings.copy(Blocks.CUT_COPPER).luminance(state -> 6));
        this.direction = direction;
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                        Hand hand, BlockHitResult hit) {
        if (world.isClient) return ActionResult.SUCCESS;
        if (player.hasVehicle()) return ActionResult.PASS;
        BlockPos axis = pos.add(2 * direction, 0, -3);
        BlockPos opposite = pos.add(4 * direction, 0, 0);
        for (int i = 1; i <= 160; i++) {
            BlockPos stop = opposite.up(i * direction);
            if (!world.getBlockState(stop).isOf(direction > 0 ? DOWN : UP)) continue;
            if (LiftCarEntity.board(player, axis, stop.getY())) return ActionResult.CONSUME;
            break;
        }
        player.sendMessage(Text.translatable("message.stratacity.lift_unavailable"), true);
        return ActionResult.CONSUME;
    }
}
