package city.strata;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

/** A small item projectile that vanishes on impact. */
public final class CartridgeEntity extends ThrownItemEntity {
    public CartridgeEntity(EntityType<? extends CartridgeEntity> type, World world) { super(type, world); }
    CartridgeEntity(World world, LivingEntity owner) { super(Expedition.ROUND_TYPE, owner, world); }

    @Override protected Item getDefaultItem() { return Expedition.AMMO; }

    @Override protected void onEntityHit(EntityHitResult hit) {
        super.onEntityHit(hit);
        if (!getWorld().isClient) hit.getEntity().damage(getDamageSources().thrown(this, getOwner()), 6);
    }

    @Override protected void onCollision(HitResult hit) {
        super.onCollision(hit);
        if (!getWorld().isClient) discard();
    }
}
