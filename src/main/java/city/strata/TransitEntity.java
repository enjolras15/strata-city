package city.strata;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Server-driven vehicles use vanilla tracking and passenger packets. */
abstract class TransitEntity extends Entity {
    private double targetX, targetY, targetZ;
    private float targetYaw;
    private int ticks;

    TransitEntity(EntityType<?> type, World world) { super(type, world); }

    @Override protected void initDataTracker() {}

    @Override public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch,
                                                         int steps, boolean interpolate) {
        targetX = x; targetY = y; targetZ = z; targetYaw = yaw;
        ticks = 2;
    }

    @Override public void tick() {
        super.tick();
        if (getWorld().isClient && ticks > 0) {
            setPosition(getX() + (targetX - getX()) / ticks, getY() + (targetY - getY()) / ticks,
                getZ() + (targetZ - getZ()) / ticks);
            setYaw(getYaw() + MathHelper.wrapDegrees(targetYaw - getYaw()) / ticks);
            ticks--;
        }
    }
}
