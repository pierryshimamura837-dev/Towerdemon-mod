package br.com.towerdemon;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Adds an AKATSUKI entry point to Minecraft and compatible third-party client screens.
 * It deliberately uses Fabric's public Screen API instead of depending on Lunar/Fast internals.
 */
public final class AkatsukiClientIntegration {
    private AkatsukiClientIntegration() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!shouldOfferButton(screen)) return;

            int x = Math.max(6, scaledWidth - 154);
            int y = Math.max(6, scaledHeight - 28);
            screen.addRenderableWidget(Button.builder(
                    Component.literal("AKATSUKI CLIENT"),
                    button -> client.setScreen(new TowerdemonScreen(screen))
            ).bounds(x, y, 148, 20).build());
        });
    }

    /** Avoid replacing screens where the player is entering text or managing an inventory. */
    public static boolean canOverlay(Screen screen) {
        if (screen == null) return true;
        if (screen instanceof TowerdemonScreen
                || screen instanceof AkatsukiPortalScreen
                || screen instanceof AkatsukiShieldScreen) return false;

        String name = screen.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        return !(name.contains("chat")
                || name.contains("sign")
                || name.contains("book")
                || name.contains("anvil")
                || name.contains("container")
                || name.contains("inventory")
                || name.contains("death")
                || name.contains("progress")
                || name.contains("connect"));
    }

    private static boolean shouldOfferButton(Screen screen) {
        return canOverlay(screen);
    }
}
