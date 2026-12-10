package city.strata;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class LiftCarEntity extends TransitEntity {
    private int departure, destination;

    public LiftCarEntity(EntityType<?> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    static boolean board(PlayerEntity player, BlockPos axis, int target, boolean freight) {
        World world = player.getWorld();
        Entity load = player.hasVehicle() ? player.getVehicle() : player;
        var car = new LiftCarEntity(freight ? Expedition.FREIGHT_TYPE : Expedition.CAR_TYPE, world);
        car.departure = axis.getY();
        car.destination = target;
        car.setPosition(axis.getX() + 0.5, axis.getY(), axis.getZ() + 0.5);
        Box route = car.getBoundingBox().stretch(0, target - axis.getY(), 0);
        if (car.exitAt(load, target) == null || world.getBlockCollisions(car, route).iterator().hasNext()
                || !world.getEntitiesByClass(LiftCarEntity.class, route, other -> true).isEmpty()) return false;
        if (!world.spawnEntity(car)) return false;
        // A load just delivered to an intermediate landing can immediately take the next cage.
        if (!load.startRiding(car, freight)) {
            car.discard();
            return false;
        }
        car.updatePassengerPosition(load);
        for (Entity passenger : load.getPassengerList()) load.updatePassengerPosition(passenger);
        car.playSound(SoundEvents.BLOCK_CHAIN_PLACE, 0.7F, 0.75F);
        return true;
    }

    @Override public void tick() {
        super.tick();
        if (getWorld().isClient) return;
        if (!hasPassengers()) { discard(); return; }
        double dy = MathHelper.clamp(destination - getY(), -0.64, 0.64);
        if (getWorld().getBlockCollisions(this, getBoundingBox().stretch(0, dy, 0)).iterator().hasNext()) {
            unload(departure);
            return;
        }
        setPosition(getX(), getY() + dy, getZ());
        if (age % 24 == 0) playSound(SoundEvents.BLOCK_CHAIN_STEP, 0.4F, 0.65F);
        if (getY() == destination && !unload(destination)) unload(departure);
    }

    private boolean unload(int stop) {
        Entity load = getFirstPassenger();
        if (load == null) return false;
        Vec3d exit = exitAt(load, stop);
        if (exit == null) return false;
        load.stopRiding();
        load.requestTeleport(exit.x, exit.y, exit.z);
        load.setVelocity(Vec3d.ZERO);
        load.fallDistance = 0;
        if (stop == destination) {
            load.streamSelfAndPassengers().filter(PlayerEntity.class::isInstance).forEach(rider ->
                ((PlayerEntity) rider).sendMessage(Text.translatable("message.stratacity.lift_arrived", stop), true));
        }
        playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.5F, 0.85F);
        discard();
        return true;
    }

    private Vec3d exitAt(Entity rider, int y) {
        for (int z = 4; z <= 9; z++) {
            for (int x : new int[]{0, -1, 1, -2, 2, -3, 3}) {
                Vec3d feet = new Vec3d(getX() + x, y, getZ() + z);
                Box space = rider.getDimensions(rider.getPose()).getBoxAt(feet);
                if (rider instanceof KettenkradEntity) space = space.stretch(0, 1.8, 0);
                if (supported(space, y - 1) && getWorld().isSpaceEmpty(rider, space)) return feet;
            }
        }
        return null;
    }

    private boolean supported(Box box, int floorY) {
        for (int x = MathHelper.floor(box.minX); x <= MathHelper.floor(box.maxX - 0.000001); x++) {
            for (int z = MathHelper.floor(box.minZ); z <= MathHelper.floor(box.maxZ - 0.000001); z++) {
                BlockPos floor = new BlockPos(x, floorY, z);
                if (!getWorld().getBlockState(floor).isSideSolidFullSquare(getWorld(), floor, Direction.UP)) return false;
            }
        }
        return true;
    }

    @Override public Vec3d updatePassengerForDismount(LivingEntity rider) {
        int near = Math.abs(getY() - destination) < Math.abs(getY() - departure) ? destination : departure;
        Vec3d exit = exitAt(rider, near);
        if (exit == null) exit = exitAt(rider, near == departure ? destination : departure);
        return exit != null ? exit : super.updatePassengerForDismount(rider);
    }

    @Override public double getMountedHeightOffset() { return 0.35; }
    @Override protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("From", departure); nbt.putInt("To", destination);
    }
    @Override protected void readCustomDataFromNbt(NbtCompound nbt) {
        departure = nbt.getInt("From"); destination = nbt.getInt("To");
    }
}
