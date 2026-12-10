package city.strata.mixin;

import city.strata.ShuumatsuScript;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CreativeInventoryScreen.class)
abstract class CreativeSearchMixin {
    @Redirect(method = "search", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;getText()Ljava/lang/String;"))
    private String searchByReading(TextFieldWidget field) {
        String query = field.getText();
        return ShuumatsuScript.LANGUAGE.equals(MinecraftClient.getInstance().getLanguageManager().getLanguage())
            ? ShuumatsuScript.encode(query) : query;
    }
}
