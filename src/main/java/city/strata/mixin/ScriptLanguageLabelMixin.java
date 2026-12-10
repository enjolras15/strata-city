package city.strata.mixin;

import city.strata.ShuumatsuScript;
import net.minecraft.client.resource.language.LanguageDefinition;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LanguageDefinition.class)
abstract class ScriptLanguageLabelMixin {
    @Shadow public abstract String name();
    @Shadow public abstract String region();

    @Inject(method = "getDisplayText", at = @At("HEAD"), cancellable = true)
    private void useJapaneseParentheses(CallbackInfoReturnable<Text> result) {
        if ("終末文字".equals(region()) && ShuumatsuScript.NAME.equals(name())) {
            result.setReturnValue(Text.literal(name() + "（終末文字）"));
        }
    }
}
