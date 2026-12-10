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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class LiftCarEntity extends TransitEntity {
    private int departure, destination;

    public LiftCarEntity(EntityType<?> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    static boolean board(PlayerEntity player, BlockPos axis, int target) {
        World world = player.getWorld();
        var car = new LiftCarEntity(Expedition.CAR_TYPE, world);
        car.departure = axis.getY();
        car.destination = target;
        car.setPosition(axis.getX() + 0.5, axis.getY(), axis.getZ() + 0.5);
        Box route = car.getBoundingBox().stretch(0, target - axis.getY(), 0);
        if (car.exitAt(player, target) == null || world.getBlockCollisions(car, route).iterator().hasNext()
                || !world.getEntitiesByClass(LiftCarEntity.class, route, other -> true).isEmpty()) return false;
        if (!world.spawnEntity(car)) return false;
        if (!player.startRiding(car)) {
            car.discard();
            return false;
        }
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
        if (getY() == destination) unload(destination);
    }

    private void unload(int stop) {
        for (Entity rider : getPassengerList()) {
            if (rider instanceof LivingEntity living) {
                Vec3d exit = exitAt(living, stop);
                if (exit == null) exit = updatePassengerForDismount(living);
                rider.stopRiding();
                rider.requestTeleport(exit.x, exit.y, exit.z);
                rider.fallDistance = 0;
                if (rider instanceof PlayerEntity player && stop == destination)
                    player.sendMessage(Text.translatable("message.stratacity.lift_arrived", stop), true);
            }
        }
        playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.5F, 0.85F);
        discard();
    }

    private Vec3d exitAt(LivingEntity rider, int y) {
        for (int z = 4; z <= 9; z++) {
            for (int x : new int[]{0, -1, 1, -2, 2, -3, 3}) {
                Vec3d feet = new Vec3d(getX() + x, y, getZ() + z);
                BlockPos floor = BlockPos.ofFloored(feet).down();
                if (getWorld().getBlockState(floor).isSideSolidFullSquare(getWorld(), floor, net.minecraft.util.math.Direction.UP)
                        && getWorld().isSpaceEmpty(rider, rider.getDimensions(rider.getPose()).getBoxAt(feet))) return feet;
            }
        }
        return null;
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
