package city.strata.mixin;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import city.strata.Expedition;
import city.strata.LiftControlBlock;
import city.strata.RestSeatBlock;
import net.minecraft.item.ItemConvertible;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemGroup.class)
abstract class ItemGroupMixin {
    @Inject(method = "updateEntries", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemGroup;reloadSearchProvider()V"))
    private void addCityItems(ItemGroup.DisplayContext context, CallbackInfo callback) {
        ItemGroup group = (ItemGroup) (Object) this;
        Identifier id = Registries.ITEM_GROUP.getId(group);
        if (id == null || !id.getNamespace().equals("minecraft")) return;
        ItemConvertible[] items = switch (id.getPath()) {
            case "functional_blocks" -> new ItemConvertible[]{
                Registries.ITEM.get(new Identifier("stratacity", "drawer_panel")), LiftControlBlock.UP, LiftControlBlock.DOWN, RestSeatBlock.CHAIR};
            case "tools_and_utilities" -> new ItemConvertible[]{Expedition.KETTENKRAD};
            case "combat" -> new ItemConvertible[]{Expedition.RIFLE, Expedition.AMMO};
            case "food_and_drinks" -> new ItemConvertible[]{Expedition.RATION};
            default -> null;
        };
        if (items == null) return;
        for (ItemConvertible item : items) {
            ItemStack stack = new ItemStack(item);
            group.getDisplayStacks().add(stack);
            group.getSearchTabStacks().add(stack);
        }
    }
}
