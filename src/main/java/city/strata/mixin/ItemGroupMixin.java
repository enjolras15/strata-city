package city.strata.mixin;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemGroup.class)
abstract class ItemGroupMixin {
    @Inject(method = "updateEntries", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemGroup;reloadSearchProvider()V"))
    private void addPanel(ItemGroup.DisplayContext context, CallbackInfo callback) {
        ItemGroup group = (ItemGroup) (Object) this;
        if (group != Registries.ITEM_GROUP.get(new Identifier("minecraft", "functional_blocks"))) return;
        ItemStack panel = new ItemStack(Registries.ITEM.get(new Identifier("stratacity", "drawer_panel")));
        group.getDisplayStacks().add(panel);
        group.getSearchTabStacks().add(panel);
    }
}
