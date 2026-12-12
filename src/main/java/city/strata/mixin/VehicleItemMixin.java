package city.strata.mixin;

import city.strata.Expedition;
import city.strata.KettenkradModel;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuiltinModelItemRenderer.class)
abstract class VehicleItemMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void drawParkedVehicle(ItemStack item, ModelTransformationMode mode, MatrixStack matrices,
                                   VertexConsumerProvider vertices, int light, int overlay, CallbackInfo ci) {
        if (!item.isOf(Expedition.KETTENKRAD)) return;
        matrices.push();
        matrices.translate(.5, -.1, .5);
        KettenkradModel.render(matrices, vertices, light, overlay, 0, 0);
        matrices.pop();
        ci.cancel();
    }
}
