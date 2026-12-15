package br.com.towerdemon;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Client-only informational commands for AKATSUKI CLIENT. */
public final class AkatsukiCommands {
    private AkatsukiCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("ak")
                .then(literal("help").executes(context -> {
                    var source = context.getSource();
                    source.sendFeedback(Component.literal("§c§lAKATSUKI CLIENT §7- Ajuda"));
                    source.sendFeedback(Component.literal("§c/ak help §7- mostra esta lista"));
                    source.sendFeedback(Component.literal("§c/ak cosmeticos §7- mostra os cosméticos locais"));
                    source.sendFeedback(Component.literal("§7Comandos administrativos exigem autenticação e cargo Owner/Admin."));
                    return 1;
                }))
                .then(literal("cosmeticos").executes(context -> {
                    var source = context.getSource();
                    source.sendFeedback(Component.literal("§cCabeça: §f" + ModConfig.headCosmetic));
                    source.sendFeedback(Component.literal("§cOmbro: §f" + ModConfig.shoulderCosmetic));
                    return 1;
                }))
            )
        );
    }
}
