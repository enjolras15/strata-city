package city.strata.mixin;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.schema.Schema3325;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Schema3325.class)
abstract class TransitSchemaMixin {
    @Inject(method = "registerEntities", at = @At("RETURN"), remap = false)
    private void registerTransit(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> result) {
        schema.registerSimple(result.getReturnValue(), "stratacity:kettenkrad");
        schema.registerSimple(result.getReturnValue(), "stratacity:lift_car");
        schema.registerSimple(result.getReturnValue(), "stratacity:freight_lift");
        schema.registerSimple(result.getReturnValue(), "stratacity:cartridge");
    }
}
