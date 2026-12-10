package city.strata;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Blocks;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class DrawerBlocks {
    private DrawerBlocks() {}

    static final DrawerPanelBlock PANEL = new DrawerPanelBlock(
        AbstractBlock.Settings.copy(Blocks.IRON_BLOCK).strength(3.5F).nonOpaque());

    public static void register() {
        Registry.register(Registries.BLOCK, new Identifier("stratacity", "drawer_panel"), PANEL);
    }

    public static void registerItem() {
        Items.register(PANEL);
    }
}
