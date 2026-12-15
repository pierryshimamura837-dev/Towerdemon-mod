package br.com.towerdemon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;

/**
 * Local-only decorative layer. It deliberately renders only the local player's
 * avatar, so other players never receive or see these cosmetic selections.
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
            pose.translate(0.0, -0.53, 0.0);
            pose.scale(0.115f, 0.115f, 0.115f);
            if ("CROWN".equals(head)) renderCrown(pose, queue, light);
            else if ("SANTA".equals(head)) renderSantaHat(pose, queue, light);
            else if ("HORNS".equals(head)) renderHorns(pose, queue, light);
            pose.popPose();
        }

        if (!"NONE".equals(shoulder)) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            // The avatar's right shoulder, slightly above and behind the arm.
            pose.translate(-0.34, -0.30, 0.02);
            pose.scale(0.16f, 0.16f, 0.16f);
            if ("DOG".equals(shoulder)) renderDog(pose, queue, light);
            else if ("DRAGON".equals(shoulder)) {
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
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * i / 8.0;
            block(pose, queue, light, gold, Math.cos(a) * 1.65, 0.0, Math.sin(a) * 1.65);
            if (i % 2 == 0) block(pose, queue, light, gold, Math.cos(a) * 1.65, -0.85, Math.sin(a) * 1.65);
        }
        block(pose, queue, light, Blocks.GOLD_BLOCK.defaultBlockState(), 0, -0.55, 0);
    }

    private static void renderSantaHat(PoseStack pose, SubmitNodeCollector queue, int light) {
        var red = Blocks.RED_WOOL.defaultBlockState();
        var white = Blocks.WHITE_WOOL.defaultBlockState();
        block(pose, queue, light, red, 0, -0.15, 0);
        block(pose, queue, light, red, 0, -1.05, 0);
        block(pose, queue, light, red, 0, -1.85, 0);
        block(pose, queue, light, white, 0, -2.45, 0);
    }

    private static void renderHorns(PoseStack pose, SubmitNodeCollector queue, int light) {
        var horn = Blocks.BONE_BLOCK.defaultBlockState();
        block(pose, queue, light, horn, -1.55, -0.2, 0);
        block(pose, queue, light, horn, -2.15, -0.9, 0);
        block(pose, queue, light, horn, 1.55, -0.2, 0);
        block(pose, queue, light, horn, 2.15, -0.9, 0);
    }

    private static void renderDog(PoseStack pose, SubmitNodeCollector queue, int light) {
        var brown = Blocks.BROWN_WOOL.defaultBlockState();
        var tan = Blocks.TAN_TERRACOTTA.defaultBlockState();
        var dark = Blocks.BLACK_WOOL.defaultBlockState();
        block(pose, queue, light, brown, 0, 0, 0);
        block(pose, queue, light, tan, 0, -0.75, -0.35);
        block(pose, queue, light, brown, -0.45, -1.35, -0.35);
        block(pose, queue, light, brown, 0.45, -1.35, -0.35);
        block(pose, queue, light, dark, -0.18, -0.78, -0.72);
        block(pose, queue, light, dark, 0.18, -0.78, -0.72);
    }
}
