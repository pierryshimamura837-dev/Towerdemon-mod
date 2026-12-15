package br.com.towerdemon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import static net.minecraft.commands.Commands.literal;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class TowerdemonClient implements ClientModInitializer {
    private static KeyMapping openMenu;
    private static final Map<Integer, Boolean> DOWN = new HashMap<>();
    private static final Map<Integer, Integer> PENDING = new HashMap<>();
    private static final Map<Integer, Integer> PREVIOUS = new HashMap<>();
    private static final Map<Integer, Integer> RETURN_TICKS = new HashMap<>();

    @Override public void onInitializeClient() {
        ModConfig.load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("ak")
                .then(literal("help").executes(context -> {
                    var source = context.getSource();
                    source.sendFeedback(Component.literal("§c§lAKATSUKI CLIENT §7- Ajuda"));
                    source.sendFeedback(Component.literal("§c/ak help §7- mostra esta lista"));
                    source.sendFeedback(Component.literal("§c/ak cosmeticos §7- mostra seus cosméticos locais"));
                    source.sendFeedback(Component.literal("§7Comandos administrativos exigem uma conta autenticada e permissão Owner/Admin."));
                    return 1;
                }))
                .then(literal("cosmeticos").executes(context -> {
                    var source = context.getSource();
                    source.sendFeedback(Component.literal("§cCosmético de cabeça: §f" + ModConfig.headCosmetic));
                    source.sendFeedback(Component.literal("§cCosmético de ombro: §f" + ModConfig.shoulderCosmetic));
                    return 1;
                }))
            )
        );
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof AvatarRenderer<?> avatar) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                        (RenderLayerParent<AvatarRenderState, PlayerModel>) avatar;
                helper.register(new TowerdemonCosmeticLayer(parent));
            }
        });
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.akatsuki_client.open_menu", GLFW.GLFW_KEY_M, KeyMapping.Category.MISC));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            resetRuntime();
            ModConfig.load();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                if (client.screen == null) client.setScreen(new TowerdemonScreen());
            }

            if (client.player == null || client.screen != null || !client.isWindowActive()) {
                resetRuntime();
                return;
            }

            Set<Integer> activeKeys = new HashSet<>();
            for (KeybindEntry entry : ModConfig.KEYBINDS) {
                if (entry == null || entry.keyCode <= 0 || entry.slot < 1 || entry.slot > 9) continue;
                int key = entry.keyCode;
                activeKeys.add(key);
                boolean down = InputConstants.isKeyDown(client.getWindow(), key);
                boolean wasDown = DOWN.getOrDefault(key, false);
                DOWN.put(key, down);

                if (down && !wasDown) {
                    PREVIOUS.put(key, client.player.getInventory().getSelectedSlot());
                    client.player.getInventory().setSelectedSlot(entry.slot - 1);
                    if (entry.secondSlot > 0) {
                        int wait = Math.max(0, Math.min(30, entry.delaySeconds)) * 20;
                        if (wait == 0) runSecond(client, entry);
                        else PENDING.put(key, wait);
                    } else {
                        startReturn(entry);
                    }
                }

                Integer pending = PENDING.get(key);
                if (pending != null) {
                    if (pending <= 1) {
                        PENDING.remove(key);
                        runSecond(client, entry);
                    } else {
                        PENDING.put(key, pending - 1);
                    }
                }

                Integer remaining = RETURN_TICKS.get(key);
                if (remaining != null) {
                    if (remaining <= 1) {
                        Integer old = PREVIOUS.remove(key);
                        if (old != null) client.player.getInventory().setSelectedSlot(old);
                        RETURN_TICKS.remove(key);
                    } else {
                        RETURN_TICKS.put(key, remaining - 1);
                    }
                }
            }

            DOWN.keySet().removeIf(key -> !activeKeys.contains(key));
            PENDING.keySet().removeIf(key -> !activeKeys.contains(key));
            PREVIOUS.keySet().removeIf(key -> !activeKeys.contains(key));
            RETURN_TICKS.keySet().removeIf(key -> !activeKeys.contains(key));
        });
    }

    private static void resetRuntime() {
        DOWN.clear();
        PENDING.clear();
        PREVIOUS.clear();
        RETURN_TICKS.clear();
    }

    private static void runSecond(Minecraft client, KeybindEntry entry) {
        if (client.player != null && entry.secondSlot >= 1 && entry.secondSlot <= 9) {
            client.player.getInventory().setSelectedSlot(entry.secondSlot - 1);
        }
        startReturn(entry);
    }

    private static void startReturn(KeybindEntry entry) {
        if (entry.returnToPrevious) {
            RETURN_TICKS.put(entry.keyCode, Math.max(1, Math.min(30, entry.returnDelaySeconds)) * 20);
        }
    }

    public static boolean keyInUse(int keyCode, KeybindEntry except) {
        return ModConfig.KEYBINDS.stream().anyMatch(e -> e != except && e.keyCode == keyCode);
    }

    public static String keyName(int keyCode) {
        if (keyCode <= 0) return "NÃO DEFINIDA";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null) return name.toUpperCase();
        return switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE -> "ESPAÇO";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "SHIFT ESQ.";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "SHIFT DIR.";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "CTRL ESQ.";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "CTRL DIR.";
            default -> "TECLA " + keyCode;
        };
    }
}
