package city.strata;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** One model for the parked vehicle, moving entity and inventory. Dimensions are in sixteenths. */
public final class KettenkradModel {
    private static final RenderLayer PAINT = RenderLayer.getEntityCutout(
        new Identifier("minecraft", "textures/block/white_wool.png"));
    private static final int SAND = 0xc1ae95, PANEL = 0x96846e, EDGE = 0xe1cbb0, LENS = 0xfff7d9;
    private static final int STEEL = 0x525652, BRIGHT = 0x93988a, RUBBER = 0x292a28, TREAD = 0x3d3c35;
    private static final int LEATHER = 0x704831, SEAM = 0xa9794a, CANVAS = 0xb0a27d;
    private static final float END_RADIUS = 4.55F, STRAIGHT = 20F;
    private static final float HALF_TRACK = STRAIGHT + MathHelper.PI * END_RADIUS;
    private static final Parts BODY = body(), FORK = fork(), WHEEL = frontWheel();
    private static final Parts ROLLERS = rollers(), SHOE = trackShoe();

    private KettenkradModel() {}

    private record Piece(ModelPart.Cuboid shape, int color, float tilt) {}

    private static final class Parts {
        private final List<Piece> pieces = new ArrayList<>();

        void box(int color, float x, float y, float z, float w, float h, float d) {
            tilted(color, 0, x, y, z, w, h, d);
        }

        void tilted(int color, float degrees, float x, float y, float z, float w, float h, float d) {
            ModelPart.Cuboid shape = new ModelPart.Cuboid(0, 0, x, y, z, w, h, d,
                0, 0, 0, false, 128, 64, EnumSet.allOf(Direction.class));
            pieces.add(new Piece(shape, color, degrees));
        }

        void draw(MatrixStack stack, VertexConsumer vertices, int light, int overlay) {
            for (Piece piece : pieces) {
                ModelPart.Cuboid box = piece.shape;
                if (piece.tilt != 0) {
                    float y = (box.minY + box.maxY) / 32F, z = (box.minZ + box.maxZ) / 32F;
                    stack.push();
                    stack.translate(0, y, z);
                    stack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(piece.tilt));
                    stack.translate(0, -y, -z);
                }
                int rgb = piece.color;
                box.renderCuboid(stack.peek(), vertices, rgb == LENS ? 0xf000f0 : light, overlay,
                    (rgb >> 16) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1);
                if (piece.tilt != 0) stack.pop();
            }
        }
    }

    private static Parts body() {
        Parts p = new Parts();
        p.box(STEEL, -7.2F, 3, -18, 14.4F, 6, 26);
        p.box(PANEL, -8, 7, -20, 16, 5, 29);
        p.box(SAND, -8.4F, 10, -20.4F, 16.8F, 3, 15);
        p.box(PANEL, -7, 12, -5, 14, 1, 14);
        p.box(STEEL, -4, 10, 8, 8, 3, 6);
        p.tilted(SAND, -23, -4, 11, 8, 8, 6, 3);
        // Low separated cushions line up with the two server passenger positions.
        p.box(LEATHER, -6.5F, 12.8F, -18, 13, 1.6F, 7);
        p.box(SEAM, -6.5F, 13.4F, -18.1F, 13, .32F, 7.2F);
        p.tilted(LEATHER, -8, -6.5F, 13.4F, -19, 13, 5, 1.6F);
        p.box(STEEL, -2.1F, 12, -2.5F, 4.2F, 3, 6);
        p.box(LEATHER, -4, 14.5F, -2.9F, 8, 1.6F, 7.5F);
        p.box(SEAM, -4.05F, 15.55F, -3, 8.1F, .26F, 7.7F);
        p.box(SAND, -7.8F, 12, -10, 15.6F, 3.1F, 6.8F);
        for (int i = -5; i <= 5; i += 2)
            p.box(RUBBER, i, 15.1F, -9, 1, .15F, 5);
        // Twin fenders, scuffed rails, grab bars and side lockers.
        for (int sign : new int[]{-1, 1}) {
            float x = sign * 10;
            p.box(SAND, x - 3.1F, 10.8F, -20.4F, 6.2F, 1.1F, 30.2F);
            p.box(EDGE, sign * 13 - .16F, 11.55F, -20, .32F, .43F, 29.5F);
            p.tilted(PANEL, 25, x - 3, 9.5F, 9.35F, 6, 1, 4);
            p.box(SAND, x - 2.7F, 11.9F, -16, 5.4F, 3.7F, 9);
            p.box(PANEL, x - 2.8F, 15.5F, -16.2F, 5.6F, .55F, 9.4F);
            p.box(BRIGHT, sign * 12.8F - .22F, 14, -12, .44F, 1.8F, 1.4F);
            p.box(PANEL, x - 2.1F, 11.9F, -5, 4.2F, 2.4F, 10);
            for (int z : new int[]{-4, 3}) p.box(STEEL, x - .35F, 14, z, .7F, 2, .75F);
            p.box(BRIGHT, x - .35F, 15.7F, -4.05F, .7F, .65F, 7.85F);
            p.box(0xa6462e, sign * 10 - 1, 10.3F, -20.8F, 2, 1.5F, .5F);
            for (int z = -18; z <= 8; z += 5)
                p.box(STEEL, sign * 13.15F - .18F, 11.05F, z, .36F, .45F, .45F);
        }
        // Flat side shields wrap the riding well. The stencil is painted in
        // narrow bars on the two aprons, independent of the selected game font.
        for (int side : new int[]{-1, 1}) {
            float face = side * 12.6F;
            p.box(SAND, face - .35F, 11.9F, -5, .7F, 5.2F, 14.5F);
            p.box(PANEL, face - .4F, 17.05F, -5, .8F, .28F, 14.5F);
            float ink = face + side * .39F - .06F;
            p.box(TREAD, ink, 13.25F, 5.9F, .12F, 2.55F, .28F);
            p.box(TREAD, ink, 14.35F, 4.85F, .12F, .3F, 2.4F);
            for (int i = 0; i < 3; i++) {
                float z = 1.35F - (side > 0 ? i : 2 - i) * 2.05F;
                p.box(TREAD, ink, 13.3F, z, .12F, .28F, 1.45F);
                p.box(TREAD, ink, 15.43F, z, .12F, .28F, 1.45F);
                p.box(TREAD, ink, 13.58F, z + (side > 0 ? 1.18F : 0), .12F, 1.85F, .27F);
                p.box(TREAD, ink, 13.58F, z + (side < 0 ? 1.18F : 0), .12F, i == 1 ? .91F : 1.85F, .27F);
                if (i != 0) p.box(TREAD, ink, 14.3F, z + .27F, .12F, .28F, .91F);
            }
        }
        p.box(PANEL, 9.5F, 15.8F, -15, 1.25F, 2, 1.25F);
        p.box(STEEL, 9.94F, 17.8F, -14.56F, .32F, 14, .32F);
        // A rolled blanket tied across the rear and a single laced pannier.
        p.box(CANVAS, -7, 13, -22, 14, 4, 3.4F);
        p.tilted(CANVAS, 45, -7.1F, 13.35F, -22, 14.2F, 3.4F, 3.4F);
        for (int x : new int[]{-5, 4}) p.box(LEATHER, x, 12.8F, -22.45F, 1, 4.45F, 4.3F);
        p.box(0x89724b, -13.4F, 12, -7, 3, 5, 6);
        p.box(CANVAS, -13.6F, 15.2F, -7.1F, 3.4F, 2, 6.2F);
        p.box(LEATHER, -13.8F, 12.7F, -4.6F, 3.8F, 4.7F, 1);
        p.box(STEEL, -5, 6.7F, -20.6F, 10, 3, 1);
        p.box(CANVAS, -3, 7, -20.8F, 6, 2.2F, .4F);
        for (int x : new int[]{-2, 0, 1}) p.box(RUBBER, x, 7.45F, -20.9F, .65F, 1.3F, .2F);
        return p;
    }

    private static Parts fork() {
        Parts p = new Parts();
        for (int sign : new int[]{-1, 1}) {
            float x = sign * 2.6F;
            p.tilted(SAND, -19, x - .55F, 5.6F, 2.6F, 1.1F, 13, 1.25F);
            p.tilted(EDGE, -19, x - .36F, 12, 1.8F, .72F, 7, .8F);
            p.box(RUBBER, sign * 6 - 1.6F, 19.2F, -2, 3.2F, 1.25F, 1.25F);
        }
        p.box(BRIGHT, -6, 19.4F, -1.8F, 12, .84F, .9F);
        p.box(SAND, -2.3F, 13.85F, 1.5F, 4.6F, .8F, 7);
        p.tilted(SAND, 34, -2.3F, 12.65F, 8, 4.6F, .8F, 3.4F);
        p.tilted(SAND, -34, -2.3F, 12.65F, -.8F, 4.6F, .8F, 3.4F);
        p.tilted(PANEL, -17, -2, 13.8F, -.4F, 4, 6, 3);
        // The high round lamp and vertical guards read from the shelter entrance.
        p.box(PANEL, -.65F, 14, 3.5F, 1.3F, 4, 1);
        for (int band = -3; band <= 3; band++) {
            float half = Math.abs(band) == 3 ? 1.35F : Math.abs(band) == 2 ? 2.25F : 2.65F;
            p.box(SAND, -half, 18.1F + band * .75F, 2.15F, half * 2, .75F, 3.5F);
            p.box(STEEL, -half, 18.1F + band * .75F, 5.65F, half * 2, .75F, .4F);
        }
        for (int i = -3; i <= 3; i++) {
            float half = Math.abs(i) == 3 ? 1.08F : Math.abs(i) == 2 ? 1.7F : 2.13F;
            p.box(LENS, i * .6F - .25F, 18.48F - half, 6.05F, .50F, half * 2, .13F);
        }
        return p;
    }

    private static Parts frontWheel() {
        Parts p = new Parts();
        for (int angle = 0; angle < 180; angle += 30) {
            p.tilted(RUBBER, angle, -1.6F, -6.5F, -1.8F, 3.2F, 13, 3.6F);
            p.tilted(PANEL, angle, -1.68F, -4.75F, -1.3F, 3.36F, 9.5F, 2.6F);
            p.tilted(BRIGHT, angle, -1.78F, -4.4F, -.16F, 3.56F, 8.8F, .32F);
        }
        p.box(PANEL, -2.4F, -1.6F, -1.6F, 4.8F, 3.2F, 3.2F);
        p.box(BRIGHT, -3.3F, -.7F, -.7F, 6.6F, 1.4F, 1.4F);
        return p;
    }

    private static Parts rollers() {
        Parts p = new Parts();
        for (int sign : new int[]{-1, 1}) {
            float x = sign * 10.2F;
            for (int angle : new int[]{0, 45}) {
                p.tilted(RUBBER, angle, x - 2, -3.65F, -1.55F, 4, 7.3F, 3.1F);
                p.tilted(RUBBER, angle, x - 2, -1.55F, -3.65F, 4, 3.1F, 7.3F);
                p.tilted(SAND, angle, x - 2.1F, -2.4F, -2.4F, 4.2F, 4.8F, 4.8F);
            }
            p.box(PANEL, x - 2.3F, -1.4F, -1.4F, 4.6F, 2.8F, 2.8F);
            p.box(BRIGHT, x - 2.5F, -.6F, -.6F, 5, 1.2F, 1.2F);
            p.box(EDGE, x - 2.2F, 1.55F, -.3F, 4.4F, .65F, .6F);
        }
        return p;
    }

    private static Parts trackShoe() {
        Parts p = new Parts();
        for (float x : new float[]{-10.2F, 10.2F}) {
            p.box(TREAD, x - 2.55F, -.46F, -1.04F, 5.1F, .92F, 2.08F);
            p.box(STEEL, x - 2.72F, .4F, -.32F, 5.44F, .43F, .64F);
        }
        return p;
    }

    public static void render(MatrixStack stack, VertexConsumerProvider consumers, int light,
                              int overlay, float travel, float steer) {
        VertexConsumer vertices = consumers.getBuffer(PAINT);
        BODY.draw(stack, vertices, light, overlay);
        stack.push();
        stack.translate(0, 0, 13 / 16F);
        stack.multiply(RotationAxis.POSITIVE_Y.rotation(steer));
        FORK.draw(stack, vertices, light, overlay);
        stack.translate(0, 6.7F / 16F, 5 / 16F);
        stack.multiply(RotationAxis.POSITIVE_X.rotation(travel / 6.7F));
        WHEEL.draw(stack, vertices, light, overlay);
        stack.pop();

        for (int z = -15; z <= 5; z += 5) {
            stack.push();
            stack.translate(0, 5.4F / 16F, z / 16F);
            if (z == -10 || z == 0) stack.scale(.94F, 1, 1);
            stack.multiply(RotationAxis.POSITIVE_X.rotation(travel / 3.65F));
            ROLLERS.draw(stack, vertices, light, overlay);
            stack.pop();
        }
        // Wrap individual links around the two straight runs and the end wheels.
        float pitch = HALF_TRACK / 16;
        for (int i = 0; i < 32; i++) {
            float along = MathHelper.floorMod(travel, pitch) + (i % 16) * pitch;
            float angle = Math.max(0, along - STRAIGHT) / END_RADIUS;
            float y = END_RADIUS * MathHelper.cos(angle);
            float z = Math.min(along, STRAIGHT) - STRAIGHT / 2 + END_RADIUS * MathHelper.sin(angle);
            int sign = i < 16 ? 1 : -1;
            stack.push();
            stack.translate(0, (5.4F + sign * y) / 16, (-5 + sign * z) / 16);
            stack.multiply(RotationAxis.POSITIVE_X.rotation(i < 16 ? angle : angle + MathHelper.PI));
            SHOE.draw(stack, vertices, light, overlay);
            stack.pop();
        }
    }
}
