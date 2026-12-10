package city.strata;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class CityClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ResourceManagerHelper.registerBuiltinResourcePack(new Identifier("stratacity", "shuumatsu"),
            FabricLoader.getInstance().getModContainer("stratacity").orElseThrow(),
            Text.literal("Strata City / 終末文字"), ResourcePackActivationType.ALWAYS_ENABLED);
    }
}
