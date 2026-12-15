package br.com.towerdemon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;

/**
 * Client-only decorative layer. It renders only the local player's avatar.
 * All geometry is built from vanilla 3D block models, so no external model
 * loader or server resource is required.
 */
public final class TowerdemonCosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public TowerdemonCosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector queue, int light,
                       AvatarRenderState state, float limbAngle, float limbDistance) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId() || state.isInvisible) return;

        String head = ModConfig.headCosmetic;
        String shoulder = ModConfig.shoulderCosmetic;

        if (!"NONE".equals(head)) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            pose.translate(0.0, -0.58, 0.0);
            pose.scale(0.16f, 0.16f, 0.16f);
            if ("CROWN".equals(head)) renderCrown(pose, queue, light);
            else if ("SANTA".equals(head)) renderSantaHat(pose, queue, light);
            else if ("HORNS".equals(head)) renderHorns(pose, queue, light);
            pose.popPose();
        }

        if (!"NONE".equals(shoulder)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            // Negative X is the player's right side in the player model.
            pose.translate(-0.38, -0.36, 0.02);
            pose.scale(0.22f, 0.22f, 0.22f);
            if ("DOG".equals(shoulder)) renderDog(pose, queue, light);
            else if ("DRAGON".equals(shoulder)) {
                pose.translate(0.0, -0.15, 0.0);
                queue.submitBlock(pose, Blocks.DRAGON_HEAD.defaultBlockState(), light, OverlayTexture.NO_OVERLAY, 0);
            }
            pose.popPose();
        }
    }

    private static void block(PoseStack pose, SubmitNodeCollector queue, int light,
                              net.minecraft.world.level.block.state.BlockState state,
                              double x, double y, double z) {
        pose.pushPose();
        pose.translate(x, y, z);
        queue.submitBlock(pose, state, light, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();
    }

    private static void renderCrown(PoseStack pose, SubmitNodeCollector queue, int light) {
        var gold = Blocks.GOLD_BLOCK.defaultBlockState();
        var red = Blocks.REDSTONE_BLOCK.defaultBlockState();
        var blue = Blocks.LAPIS_BLOCK.defaultBlockState();
        var green = Blocks.EMERALD_BLOCK.defaultBlockState();

        // Rounded-looking band and raised points, assembled from actual 3D models.
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * i / 8.0;
            double x = Math.cos(a) * 1.55;
            double z = Math.sin(a) * 1.55;
            block(pose, queue, light, gold, x, 0.0, z);
            if (i % 2 == 0) {
                block(pose, queue, light, gold, x, -0.9, z);
                block(pose, queue, light, gold, x * 0.82, -1.55, z * 0.82);
            }
        }
        block(pose, queue, light, gold, 0.0, -0.45, 0.0);
        block(pose, queue, light, red, 0.0, -1.0, -0.15);
        block(pose, queue, light, blue, -0.85, -0.9, 0.0);
        block(pose, queue, light, green, 0.85, -0.9, 0.0);
    }

    private static void renderSantaHat(PoseStack pose, SubmitNodeCollector queue, int light) {
        var red = Blocks.RED_WOOL.defaultBlockState();
        var white = Blocks.WHITE_WOOL.defaultBlockState();
        block(pose, queue, light, white, 0.0, 0.05, 0.0);
        block(pose, queue, light, red, 0.0, -0.75, 0.0);
        block(pose, queue, light, red, 0.0, -1.55, 0.12);
        block(pose, queue, light, red, 0.0, -2.25, 0.28);
        block(pose, queue, light, white, 0.0, -2.85, 0.38);
    }

    private static void renderHorns(PoseStack pose, SubmitNodeCollector queue, int light) {
        var horn = Blocks.BONE_BLOCK.defaultBlockState();
        var dark = Blocks.BROWN_TERRACOTTA.defaultBlockState();
        block(pose, queue, light, dark, -1.45, 0.0, 0.0);
        block(pose, queue, light, horn, -1.8, -0.55, 0.0);
        block(pose, queue, light, horn, -2.25, -1.1, 0.05);
        block(pose, queue, light, dark, 1.45, 0.0, 0.0);
        block(pose, queue, light, horn, 1.8, -0.55, 0.0);
        block(pose, queue, light, horn, 2.25, -1.1, 0.05);
    }

    private static void renderDog(PoseStack pose, SubmitNodeCollector queue, int light) {
        var brown = Blocks.BROWN_WOOL.defaultBlockState();
        var tan = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        var cream = Blocks.WHITE_WOOL.defaultBlockState();
        var dark = Blocks.BLACK_WOOL.defaultBlockState();

        // Head, ears, muzzle, chest and body.
        block(pose, queue, light, brown, 0.0, -0.15, -0.55);
        block(pose, queue, light, dark, -0.42, -0.05, -0.55);
        block(pose, queue, light, dark, 0.42, -0.05, -0.55);
        block(pose, queue, light, tan, 0.0, -0.52, -0.9);
        block(pose, queue, light, cream, 0.0, -0.72, -0.93);
        block(pose, queue, light, dark, -0.18, -0.42, -0.98);
        block(pose, queue, light, dark, 0.18, -0.42, -0.98);
        block(pose, queue, light, brown, 0.0, -0.48, 0.18);
        block(pose, queue, light, cream, 0.0, -0.5, -0.2);

        // Four short legs and a raised tail.
        block(pose, queue, light, brown, -0.38, -1.0, -0.12);
        block(pose, queue, light, brown, 0.38, -1.0, -0.12);
        block(pose, queue, light, brown, -0.38, -1.0, 0.48);
        block(pose, queue, light, brown, 0.38, -1.0, 0.48);
        block(pose, queue, light, tan, 0.0, -0.2, 0.82);
        block(pose, queue, light, brown, 0.0, -0.65, 0.98);
    }
}
