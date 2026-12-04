package city.strata.mixin;

import city.strata.DrawerBlocks;
import net.minecraft.block.Blocks;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Blocks.class)
abstract class BlocksMixin {
    // In 1.20.1, vanilla has registered its blocks here and is about to enumerate their states.
    @Inject(method = "<clinit>", at = @At(value = "FIELD",
        target = "Lnet/minecraft/block/Blocks;DECORATED_POT:Lnet/minecraft/block/Block;",
        opcode = Opcodes.PUTSTATIC, shift = At.Shift.AFTER))
    private static void registerDrawer(CallbackInfo callback) {
        DrawerBlocks.register();
    }
}
