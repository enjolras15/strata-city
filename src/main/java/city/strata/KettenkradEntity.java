package city.strata;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class KettenkradEntity extends TransitEntity {
    private double speed;
    private float travel, lastTravel, steer, lastSteer;

    public KettenkradEntity(EntityType<?> type, World world) {
        super(type, world);
        setStepHeight(0.65F);
    }

    @Override public void tick() {
        double x = getX(), z = getZ();
        float yawBefore = getYaw();
        super.tick();
        if (getWorld().isClient) {
            lastTravel = travel;
            lastSteer = steer;
            double yaw = Math.toRadians(getYaw());
            double forward = (getZ() - z) * Math.cos(yaw) - (getX() - x) * Math.sin(yaw);
            // Teleports at a lift landing must not spin up the tracks.
            if (!hasVehicle() && Math.abs(forward) < 1) travel += (float) forward * 16;
            float turn = MathHelper.wrapDegrees(yawBefore - getYaw());
            steer += (MathHelper.clamp(turn * .055F, -.48F, .48F) - steer) * .5F;
            return;
        }
        if (hasVehicle()) {
            speed = 0;
            setVelocity(Vec3d.ZERO);
            return;
        }
        double target = 0;
        if (getFirstPassenger() instanceof PlayerEntity driver) {
            float throttle = MathHelper.clamp(driver.forwardSpeed, -1, 1);
            target = throttle * (throttle < 0 ? 0.17 : 0.38);
            float steering = driver.getYaw() - MathHelper.clamp(driver.sidewaysSpeed, -1, 1) * 32;
            setYaw(MathHelper.stepUnwrappedAngleTowards(getYaw(), steering, 9));
        }
        speed += MathHelper.clamp(target - speed, -0.045, 0.035);
        if (Math.abs(speed) < 0.001) speed = 0;
        double yaw = Math.toRadians(getYaw());
        double vertical = isTouchingWater() ? -0.04 : Math.max(-2.5, getVelocity().y - 0.08);
        Vec3d movement = new Vec3d(-Math.sin(yaw) * speed, vertical, Math.cos(yaw) * speed);
        move(MovementType.SELF, movement);
        setVelocity(0, verticalCollision ? 0 : vertical * 0.98, 0);
        if (horizontalCollision) speed *= 0.65;
        if (speed != 0 && age % 12 == 0 && isOnGround()) playSound(SoundEvents.BLOCK_CHAIN_STEP, 0.33F, 0.7F);
    }

    float trackTravel(float tickDelta) { return MathHelper.lerp(tickDelta, lastTravel, travel); }
    float steering(float tickDelta) { return MathHelper.lerp(tickDelta, lastSteer, steer); }

    @Override public boolean canHit() { return !isRemoved(); }
    @Override public boolean isCollidable() { return !isRemoved(); }
    @Override public Vec3d updatePassengerForDismount(LivingEntity rider) {
        if (getVehicle() instanceof LiftCarEntity lift) return lift.updatePassengerForDismount(rider);
        return super.updatePassengerForDismount(rider);
    }
    @Override protected boolean canAddPassenger(Entity passenger) {
        return passenger instanceof PlayerEntity && getPassengerList().size() < 2;
    }

    @Override public ActionResult interact(PlayerEntity player, Hand hand) {
        if (player.shouldCancelInteraction()) {
            if (hasPassengers()) return ActionResult.PASS;
            if (!getWorld().isClient) {
                if (!player.getAbilities().creativeMode) player.getInventory().offerOrDrop(getPickBlockStack());
                discard();
            }
        } else {
            if (!canAddPassenger(player)) return ActionResult.PASS;
            if (!getWorld().isClient && !player.startRiding(this)) return ActionResult.FAIL;
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        boolean rear = passenger != getFirstPassenger();
        double offset = rear ? -0.87 : 0.05, yaw = Math.toRadians(getYaw());
        // The rider's torso follows the saddle while their view remains free to look around.
        passenger.setBodyYaw(getYaw());
        updater.accept(passenger, getX() - Math.sin(yaw) * offset,
                getY() + (rear ? 0.88 : 0.98) + passenger.getHeightOffset(), getZ() + Math.cos(yaw) * offset);
    }

    @Override public ItemStack getPickBlockStack() { return new ItemStack(Expedition.KETTENKRAD); }
    @Override protected void writeCustomDataToNbt(NbtCompound nbt) {}
    @Override protected void readCustomDataFromNbt(NbtCompound nbt) {}
}
