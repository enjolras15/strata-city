package city.strata;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

public final class TransitRenderer<T extends Entity> extends EntityRenderer<T> {
    private final ItemRenderer items;
    private final BlockRenderManager blocks;
    private final ItemStack vehicle = new ItemStack(Expedition.KETTENKRAD);

    public TransitRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        items = ctx.getItemRenderer();
        blocks = ctx.getBlockRenderManager();
        shadowRadius = 0.85F;
    }

    @Override public void render(T entity, float yaw, float delta, MatrixStack matrices,
                                 VertexConsumerProvider vertices, int light) {
        matrices.push();
        if (entity instanceof KettenkradEntity) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
            matrices.translate(0, 1, 0);
            matrices.scale(2, 2, 2);
            items.renderItem(vehicle, ModelTransformationMode.NONE, light, OverlayTexture.DEFAULT_UV,
                    matrices, vertices, entity.getWorld(), 0);
        } else {
            boolean freight = entity.getType() == Expedition.FREIGHT_TYPE;
            if (freight) matrices.scale(1.94F, 1.39F, 1.94F);
            girder(matrices, vertices, light, Blocks.WEATHERED_CUT_COPPER, -1.20F, 0, -1.20F, 2.4F, 0.20F, 2.4F);
            if (freight) {
                for (float z : new float[]{-1.20F, 1.04F})
                    girder(matrices, vertices, light, Blocks.IRON_BLOCK, -1.20F, 2.48F, z, 2.4F, 0.14F, 0.16F);
                girder(matrices, vertices, light, Blocks.POLISHED_DEEPSLATE, -.06F, 2.55F, -1.20F, .12F, .12F, 2.4F);
            } else {
                girder(matrices, vertices, light, Blocks.POLISHED_DEEPSLATE, -1.20F, 2.48F, -1.20F, 2.4F, 0.16F, 2.4F);
            }
            for (float x : new float[]{-1.18F, 1.06F}) {
                for (float z : new float[]{-1.18F, 1.06F})
                    girder(matrices, vertices, light, Blocks.IRON_BLOCK, x, 0.2F, z, 0.12F, 2.3F, 0.12F);
                girder(matrices, vertices, light, Blocks.WEATHERED_COPPER, x, 0.95F, -1.12F, 0.12F, 0.15F, 2.24F);
            }
        }
        matrices.pop();
        super.render(entity, yaw, delta, matrices, vertices, light);
    }

    private void girder(MatrixStack matrices, VertexConsumerProvider vertices, int light, Block block,
                        float x, float y, float z, float width, float height, float length) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.scale(width, height, length);
        blocks.renderBlockAsEntity(block.getDefaultState(), matrices, vertices, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }

    @Override public Identifier getTexture(T entity) { return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE; }
}
