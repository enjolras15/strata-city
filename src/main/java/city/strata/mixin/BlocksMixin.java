package city.strata.mixin;

import city.strata.DrawerBlocks;
import city.strata.LiftControlBlock;
import city.strata.RestSeatBlock;
import city.strata.RoadHardware;
import city.strata.WaymarkBlock;
import city.strata.WorksBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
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
        WorksBlock.register();
        RoadHardware.register();
        // Retain registry keys for already saved 1.5 chunks. These are plain, breakable metal.
        for (String suffix : new String[]{"home", "wind", "temple", "field", "train", "library", "sky"}) {
            Registry.register(Registries.BLOCK, new Identifier("stratacity", "signal_" + suffix),
                    new net.minecraft.block.Block(net.minecraft.block.Block.Settings.copy(Blocks.WEATHERED_COPPER)));
        }
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "waymark"), WaymarkBlock.PLATE);
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "old_armchair"), RestSeatBlock.CHAIR);
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "lift_up"), LiftControlBlock.UP);
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "lift_down"), LiftControlBlock.DOWN);
    }
}
