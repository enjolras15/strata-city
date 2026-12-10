package city.strata;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

/** Two steel drawer fronts share one block. The lower drawer sometimes still travels. */
public final class DrawerPanelBlock extends Block {
    static final BooleanProperty MOVABLE = BooleanProperty.of("movable");
    static final BooleanProperty OPEN = Properties.OPEN;
    static final BooleanProperty KEEPSAKE = BooleanProperty.of("keepsake");

    private static final VoxelShape EXTENDED = VoxelShapes.union(VoxelShapes.fullCube(),
        Block.createCuboidShape(0, 0, -6, 16, 8, 0));

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return state.get(OPEN) ? EXTENDED : VoxelShapes.fullCube();
    }

    DrawerPanelBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(MOVABLE, false).with(OPEN, false).with(KEEPSAKE, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(MOVABLE, OPEN, KEEPSAKE);
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                              Hand hand, BlockHitResult hit) {
        if (!state.get(MOVABLE)) return ActionResult.PASS;
        boolean opening = !state.get(OPEN);
        if (opening && hit.getSide() != Direction.NORTH) return ActionResult.PASS;
        if (opening && !world.getBlockState(pos.north()).isAir()) return ActionResult.PASS;
        if (!world.isClient) {
            world.setBlockState(pos, state.with(OPEN, opening), Block.NOTIFY_ALL);
            if (opening && state.get(KEEPSAKE)) player.sendMessage(Text.translatable("message.stratacity.keepsake_cup"), true);
            world.playSound(null, pos, opening ? SoundEvents.BLOCK_BARREL_OPEN : SoundEvents.BLOCK_BARREL_CLOSE,
                SoundCategory.BLOCKS, 0.45F, 0.75F);
        }
        return ActionResult.success(world.isClient);
    }
}
