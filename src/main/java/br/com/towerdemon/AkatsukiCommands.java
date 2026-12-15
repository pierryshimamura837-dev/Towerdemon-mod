package br.com.towerdemon;

import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

/** Client commands. Privileged operations are authorized by Supabase RPCs, never locally. */
public final class AkatsukiCommands {
    private AkatsukiCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("ak")
                .then(literal("help").executes(context -> {
                    var source = context.getSource();
                    source.sendFeedback(Component.literal("§c§lAKATSUKI CLIENT §7- Comandos"));
                    source.sendFeedback(Component.literal("§c/ak help §7- lista de comandos"));
                    source.sendFeedback(Component.literal("§c/ak conta §7- abre conta, loja e inventário"));
                    source.sendFeedback(Component.literal("§c/ak coins set <jogador> <saldo> §7- define moedas (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak coins add <jogador> <quantia> §7- adiciona moedas (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak coins remove <jogador> <quantia> §7- remove moedas (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak role set <jogador> <cargo> §7- define cargo (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak role remove <jogador> §7- remove cargo (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak tag set <jogador> <tag> <cor> §7- define tag (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak tag remove <jogador> <tag> §7- remove tag (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak ban <jogador> <motivo> §7- bane jogador (Owner)"));
                    source.sendFeedback(Component.literal("§c/ak unban <jogador> §7- remove ban (Owner)"));
                    return 1;
                }))
                .then(literal("conta").executes(context -> {
                    Minecraft.getInstance().setScreen(new AkatsukiPortalScreen());
                    return 1;
                }))
                .then(literal("coins")
                    .then(literal("set").then(argument("player", StringArgumentType.word())
                        .then(argument("balance", LongArgumentType.longArg(0))
                            .executes(context -> {
                                JsonObject body = new JsonObject();
                                body.addProperty("username", StringArgumentType.getString(context, "player"));
                                body.addProperty("balance", LongArgumentType.getLong(context, "balance"));
                                admin("coins_set", body, "Saldo atualizado.");
                                return 1;
                            }))))
                    .then(literal("add").then(argument("player", StringArgumentType.word())
                        .then(argument("amount", LongArgumentType.longArg(1))
                            .executes(context -> {
                                JsonObject body = new JsonObject();
                                body.addProperty("username", StringArgumentType.getString(context, "player"));
                                body.addProperty("amount", LongArgumentType.getLong(context, "amount"));
                                admin("coins_add", body, "Moedas adicionadas.");
                                return 1;
                            }))))
                    .then(literal("remove").then(argument("player", StringArgumentType.word())
                        .then(argument("amount", LongArgumentType.longArg(1))
                            .executes(context -> {
                                JsonObject body = new JsonObject();
                                body.addProperty("username", StringArgumentType.getString(context, "player"));
                                body.addProperty("amount", LongArgumentType.getLong(context, "amount"));
                                admin("coins_remove", body, "Moedas removidas.");
                                return 1;
                            })))))
                .then(literal("role")
                    .then(literal("set").then(argument("player", StringArgumentType.word())
                        .then(argument("role", StringArgumentType.word()).executes(context -> {
                            JsonObject body = new JsonObject();
                            body.addProperty("username", StringArgumentType.getString(context, "player"));
                            body.addProperty("role", StringArgumentType.getString(context, "role"));
                            admin("role_set", body, "Cargo atualizado.");
                            return 1;
                        }))))
                    .then(literal("remove").then(argument("player", StringArgumentType.word()).executes(context -> {
                        JsonObject body = new JsonObject();
                        body.addProperty("username", StringArgumentType.getString(context, "player"));
                        admin("role_remove", body, "Cargo removido.");
                        return 1;
                    }))))
                .then(literal("tag")
                    .then(literal("set").then(argument("player", StringArgumentType.word())
                        .then(argument("tag", StringArgumentType.word())
                            .then(argument("color", StringArgumentType.word()).executes(context -> {
                                JsonObject body = new JsonObject();
                                body.addProperty("username", StringArgumentType.getString(context, "player"));
                                body.addProperty("tag", StringArgumentType.getString(context, "tag"));
                                body.addProperty("color", StringArgumentType.getString(context, "color"));
                                admin("tag_set", body, "Tag atualizada.");
                                return 1;
                            })))))
                    .then(literal("remove").then(argument("player", StringArgumentType.word())
                        .then(argument("tag", StringArgumentType.word()).executes(context -> {
                            JsonObject body = new JsonObject();
                            body.addProperty("username", StringArgumentType.getString(context, "player"));
                            body.addProperty("tag", StringArgumentType.getString(context, "tag"));
                            admin("tag_remove", body, "Tag removida.");
                            return 1;
                        })))))
                .then(literal("ban").then(argument("player", StringArgumentType.word())
                    .then(argument("reason", StringArgumentType.greedyString())
                        .executes(context -> {
                            JsonObject body = new JsonObject();
                            body.addProperty("username", StringArgumentType.getString(context, "player"));
                            body.addProperty("reason", StringArgumentType.getString(context, "reason"));
                            admin("ban", body, "Ban aplicado.");
                            return 1;
                        }))))
                .then(literal("unban").then(argument("player", StringArgumentType.word())
                    .executes(context -> {
                        JsonObject body = new JsonObject();
                        body.addProperty("username", StringArgumentType.getString(context, "player"));
                        admin("unban", body, "Ban removido.");
                        return 1;
                    })))
            )
        );
    }

    private static void admin(String action, JsonObject body, String success) {
        if (!AkatsukiApi.signedIn()) {
            Minecraft.getInstance().execute(() -> Minecraft.getInstance().gui.getChat().addMessage(Component.literal("§cEntre na conta AKATSUKI primeiro: /ak conta")));
            return;
        }
        AkatsukiApi.api(action, body, result -> {
            String message = result.has("error") ? "§c" + result.get("error").getAsString() : "§a" + success;
            Minecraft.getInstance().gui.getChat().addMessage(Component.literal(message));
        });
    }
}