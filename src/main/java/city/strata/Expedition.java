package city.strata;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public final class Expedition {
    public static final Item KETTENKRAD = new Item(new Item.Settings().maxCount(1)) {
        @Override public ActionResult useOnBlock(ItemUsageContext ctx) {
            World world = ctx.getWorld();
            if (ctx.getSide() != Direction.UP || ctx.getPlayer() == null) return ActionResult.PASS;
            var vehicle = new KettenkradEntity(TRACK_TYPE, world);
            vehicle.refreshPositionAndAngles(ctx.getBlockPos().getX() + 0.5, ctx.getHitPos().y + 0.002,
                    ctx.getBlockPos().getZ() + 0.5, ctx.getPlayerYaw(), 0);
            if (!world.isSpaceEmpty(vehicle, vehicle.getBoundingBox())) return ActionResult.FAIL;
            if (!world.isClient) {
                if (!world.spawnEntity(vehicle)) return ActionResult.FAIL;
                if (!ctx.getPlayer().getAbilities().creativeMode) ctx.getStack().decrement(1);
            }
            return ActionResult.success(world.isClient);
        }
    };
    public static final Item AMMO = new Item(new Item.Settings());
    public static final Item RIFLE = new Item(new Item.Settings().maxDamage(240)) {
        @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack gun = user.getStackInHand(hand);
            boolean creative = user.getAbilities().creativeMode;
            ItemStack ammo = ItemStack.EMPTY;
            for (int slot = 0; slot < user.getInventory().size(); slot++) {
                ItemStack stack = user.getInventory().getStack(slot);
                if (stack.isOf(AMMO)) { ammo = stack; break; }
            }
            if (!creative && ammo.isEmpty()) return TypedActionResult.fail(gun);
            if (!world.isClient) {
                var shot = new CartridgeEntity(world, user);
                shot.setVelocity(user, user.getPitch(), user.getYaw(), 0, 2.4F, 0.65F);
                if (!world.spawnEntity(shot)) return TypedActionResult.fail(gun);
                if (!creative) { ammo.decrement(1); gun.damage(1, user, p -> p.sendToolBreakStatus(hand)); }
                world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST,
                        SoundCategory.PLAYERS, 0.8F, 0.75F);
            }
            user.getItemCooldownManager().set(this, 24);
            return TypedActionResult.success(gun, world.isClient);
        }
    };
    public static final Item RATION = new Item(new Item.Settings().food(
            new FoodComponent.Builder().hunger(6).saturationModifier(0.65F).build()));

    public static final EntityType<RestSeatBlock.Occupant> SEAT_TYPE = EntityType.Builder
            .<RestSeatBlock.Occupant>create(RestSeatBlock.Occupant::new, SpawnGroup.MISC)
            .setDimensions(0.25F, 0.2F).disableSaving().disableSummon().build("stratacity:seat");
    public static final EntityType<KettenkradEntity> TRACK_TYPE = EntityType.Builder
            .<KettenkradEntity>create(KettenkradEntity::new, SpawnGroup.MISC).setDimensions(1.65F, 1.25F)
            .trackingTickInterval(1).build("stratacity:kettenkrad");
    public static final EntityType<LiftCarEntity> CAR_TYPE = EntityType.Builder
            .<LiftCarEntity>create(LiftCarEntity::new, SpawnGroup.MISC).setDimensions(2.45F, 2.7F)
            .trackingTickInterval(1).build("stratacity:lift_car");
    public static final EntityType<LiftCarEntity> FREIGHT_TYPE = EntityType.Builder
            .<LiftCarEntity>create(LiftCarEntity::new, SpawnGroup.MISC).setDimensions(4.7F, 3.75F)
            .trackingTickInterval(1).build("stratacity:freight_lift");
    public static final EntityType<CartridgeEntity> ROUND_TYPE = EntityType.Builder
            .<CartridgeEntity>create(CartridgeEntity::new, SpawnGroup.MISC).setDimensions(0.18F, 0.18F)
            .trackingTickInterval(2).build("stratacity:cartridge");

    private Expedition() {}

    public static void registerEntities() {
        Registry.register(Registries.ENTITY_TYPE, new Identifier("stratacity", "seat"), SEAT_TYPE);
        Registry.register(Registries.ENTITY_TYPE, new Identifier("stratacity", "kettenkrad"), TRACK_TYPE);
        Registry.register(Registries.ENTITY_TYPE, new Identifier("stratacity", "lift_car"), CAR_TYPE);
        Registry.register(Registries.ENTITY_TYPE, new Identifier("stratacity", "freight_lift"), FREIGHT_TYPE);
        Registry.register(Registries.ENTITY_TYPE, new Identifier("stratacity", "cartridge"), ROUND_TYPE);
    }

    public static void registerItems() {
        Items.register(new Identifier("stratacity", "kettenkrad"), KETTENKRAD);
        Items.register(new Identifier("stratacity", "type_38"), RIFLE);
        Items.register(new Identifier("stratacity", "cartridge"), AMMO);
        Items.register(new Identifier("stratacity", "ration"), RATION);
        // Old inventory stacks load as scrap. No interaction, tick, creative tab or source.
        Items.register(new Identifier("stratacity", "receiver"), new Item(new Item.Settings()));
        Items.register(LiftControlBlock.UP);
        Items.register(LiftControlBlock.DOWN);
        Items.register(RestSeatBlock.CHAIR);
    }
}
