package city.strata;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.StateManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class RestSeatBlock extends HorizontalFacingBlock {
    public static final RestSeatBlock CHAIR = new RestSeatBlock();
    private static final VoxelShape SEAT = Block.createCuboidShape(1, 0, 1, 15, 8, 15);

    private RestSeatBlock() {
        super(Settings.copy(Blocks.SPRUCE_STAIRS).nonOpaque());
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        VoxelShape back = switch (state.get(FACING)) {
            case EAST -> Block.createCuboidShape(1, 8, 1, 4, 16, 15);
            case SOUTH -> Block.createCuboidShape(1, 8, 1, 15, 16, 4);
            case WEST -> Block.createCuboidShape(12, 8, 1, 15, 16, 15);
            default -> Block.createCuboidShape(1, 8, 12, 15, 16, 15);
        };
        return VoxelShapes.union(SEAT, back);
    }

    @Override public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player,
                                        Hand hand, BlockHitResult hit) {
        if (player.hasVehicle() || player.isSneaking()) return ActionResult.PASS;
        if (world.isClient) return ActionResult.SUCCESS;
        if (!world.isSpaceEmpty(player, new Box(pos.up()))
                || !world.getEntitiesByClass(Occupant.class, new Box(pos), Entity::isAlive).isEmpty()) return ActionResult.FAIL;
        Direction facing = state.get(FACING);
        Occupant seat = new Occupant(Expedition.SEAT_TYPE, world);
        seat.setPosition(pos.getX() + .5 + facing.getOffsetX() * .12, pos.getY() + .50,
                         pos.getZ() + .5 + facing.getOffsetZ() * .12);
        if (!world.spawnEntity(seat)) return ActionResult.FAIL;
        if (!player.startRiding(seat, true)) {
            seat.discard();
            return ActionResult.FAIL;
        }
        return ActionResult.CONSUME;
    }

    /** The seat exists as an entity only while occupied. The block owns its permanent state. */
    public static final class Occupant extends Entity {
        public Occupant(EntityType<?> type, World world) {
            super(type, world);
            setNoGravity(true);
        }
        @Override public void tick() {
            super.tick();
            if (!getWorld().isClient && (!hasPassengers() || !getWorld().getBlockState(getBlockPos()).isOf(CHAIR))) discard();
        }
        @Override public double getMountedHeightOffset() { return 0.06; }
        @Override public Vec3d updatePassengerForDismount(LivingEntity rider) {
            BlockPos seat = getBlockPos();
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos feet = seat.offset(d);
                Vec3d point = Vec3d.ofBottomCenter(feet);
                if (getWorld().getBlockState(feet.down()).isSideSolidFullSquare(getWorld(), feet.down(), Direction.UP)
                        && getWorld().isSpaceEmpty(rider, rider.getDimensions(rider.getPose()).getBoxAt(point))) return point;
            }
            return super.updatePassengerForDismount(rider);
        }
        @Override protected void initDataTracker() {}
        @Override protected void readCustomDataFromNbt(NbtCompound tag) {}
        @Override protected void writeCustomDataToNbt(NbtCompound tag) {}
    }
}
