package br.com.towerdemon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.layers.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public final class TowerdemonClient implements ClientModInitializer {
    private static KeyMapping openMenu;
    private static final Map<KeybindEntry, Boolean> DOWN = new HashMap<>();
    private static final Map<KeybindEntry, Integer> PENDING = new HashMap<>();
    private static final Map<KeybindEntry, Integer> PREVIOUS = new HashMap<>();
    private static final Map<KeybindEntry, Integer> RETURN_TICKS = new HashMap<>();

    @Override public void onInitializeClient() {
        ModConfig.load();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof AvatarRenderer<?> avatar) {
                @SuppressWarnings("unchecked")
                RenderLayerParent<AvatarRenderState, PlayerModel> parent =
                        (RenderLayerParent<AvatarRenderState, PlayerModel>) avatar;
                helper.register(new TowerdemonCosmeticLayer(parent));
            }
        });
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.towerdemon.open_menu", GLFW.GLFW_KEY_M, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) if (client.screen == null) client.setScreen(new TowerdemonScreen());
            if (client.player == null || client.screen != null) return;
            long window = client.getWindow().getHandle();
            for (KeybindEntry entry : ModConfig.KEYBINDS) {
                boolean down = entry.keyCode > 0 && GLFW.glfwGetKey(window, entry.keyCode) == GLFW.GLFW_PRESS;
                boolean wasDown = DOWN.getOrDefault(entry, false);
                DOWN.put(entry, down);
                if (down && !wasDown) {
                    PREVIOUS.put(entry, client.player.getInventory().getSelectedSlot());
                    client.player.getInventory().setSelectedSlot(Math.max(0, Math.min(8, entry.slot - 1)));
                    if (entry.secondSlot > 0) {
                        int wait = Math.max(0, entry.delaySeconds * 20);
                        if (wait == 0) runSecond(client, entry);
                        else PENDING.put(entry, wait);
                    } else startReturn(entry);
                }
                Integer pending = PENDING.get(entry);
                if (pending != null) {
                    if (pending <= 1) { PENDING.remove(entry); runSecond(client, entry); }
                    else PENDING.put(entry, pending - 1);
                }
                Integer remaining = RETURN_TICKS.get(entry);
                if (remaining != null) {
                    if (remaining <= 1) {
                        Integer old = PREVIOUS.remove(entry);
                        if (old != null) client.player.getInventory().setSelectedSlot(old);
                        RETURN_TICKS.remove(entry);
                    } else RETURN_TICKS.put(entry, remaining - 1);
                }
            }
        });
    }
    private static void runSecond(net.minecraft.client.Minecraft client, KeybindEntry entry) {
        if (client.player != null && entry.secondSlot > 0)
            client.player.getInventory().setSelectedSlot(Math.max(0, Math.min(8, entry.secondSlot - 1)));
        startReturn(entry);
    }
    private static void startReturn(KeybindEntry entry) {
        if (entry.returnToPrevious) RETURN_TICKS.put(entry, Math.max(1, entry.returnDelaySeconds * 20));
    }
    public static boolean keyInUse(int keyCode, KeybindEntry except) {
        return ModConfig.KEYBINDS.stream().anyMatch(e -> e != except && e.keyCode == keyCode);
    }
    public static String keyName(int keyCode) {
        if (keyCode <= 0) return "NÃO DEFINIDA";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null) return name.toUpperCase();
        return switch (keyCode) { case GLFW.GLFW_KEY_SPACE -> "ESPAÇO"; case GLFW.GLFW_KEY_LEFT_SHIFT -> "SHIFT ESQ."; case GLFW.GLFW_KEY_RIGHT_SHIFT -> "SHIFT DIR."; case GLFW.GLFW_KEY_LEFT_CONTROL -> "CTRL ESQ."; case GLFW.GLFW_KEY_RIGHT_CONTROL -> "CTRL DIR."; default -> "TECLA " + keyCode; };
    }
}
