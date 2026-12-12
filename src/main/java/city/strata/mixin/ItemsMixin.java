package city.strata.mixin;

import city.strata.DrawerBlocks;
import city.strata.Expedition;
import city.strata.RoadHardware;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Items.class)
abstract class ItemsMixin {
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void registerPanelItem(CallbackInfo callback) {
        DrawerBlocks.registerItem();
        Expedition.registerItems();
        RoadHardware.registerItems();
    }
}
