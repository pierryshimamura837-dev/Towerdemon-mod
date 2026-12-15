package br.com.towerdemon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AkatsukiPortalScreen extends Screen {
    private enum Page { HOME, LOGIN, ACCOUNT, STORE, INVENTORY }
    private Page page = Page.HOME;
    private EditBox username, password;
    private JsonArray catalog = new JsonArray();
    private JsonArray inventory = new JsonArray();
    private String status = "";

    public AkatsukiPortalScreen() { super(Component.literal("AKATSUKI CLIENT • Conta")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
    }

    private void show(Page next) {
        page = next;
        clearWidgets();
        init();
    }

    @Override protected void init() {
        int cx = width / 2;
        button("X", cx + 145, 24, 22, this::onClose);
        switch (page) {
            case HOME -> {
                button("Minha conta", cx - 100, height / 2 - 35, 200, () -> show(AkatsukiApi.signedIn() ? Page.ACCOUNT : Page.LOGIN));
                button("Loja AKTSK", cx - 100, height / 2 - 7, 200, this::loadStore);
                button("Inventário", cx - 100, height / 2 + 21, 200, this::loadInventory);
                button("Voltar", cx - 55, height / 2 + 58, 110, this::onClose);
            }
            case LOGIN -> {
                username = new EditBox(font, cx - 110, 92, 220, 20, Component.literal("Nickname"));
                username.setMaxLength(16);
                username.setHint(Component.literal("Nickname"));
                password = new EditBox(font, cx - 110, 122, 220, 20, Component.literal("Senha"));
                password.setMaxLength(128);
                password.setHint(Component.literal("Senha"));
                addRenderableWidget(username);
                addRenderableWidget(password);
                button("Entrar", cx - 105, 160, 100, () -> authenticate("login"));
                button("Criar conta", cx + 5, 160, 100, () -> authenticate("register"));
                button("Voltar", cx - 55, height - 38, 110, () -> show(Page.HOME));
            }
            case ACCOUNT -> {
                button("Atualizar saldo", cx - 100, 115, 200, this::loadAccount);
                button("Sair", cx - 100, 145, 200, () -> {
                    ModConfig.accessToken = "";
                    ModConfig.refreshToken = "";
                    ModConfig.accountUsername = "";
                    ModConfig.coinBalance = 0;
                    ModConfig.save();
                    status = "Sessão encerrada.";
                    show(Page.HOME);
                });
                button("Voltar", cx - 55, height - 38, 110, () -> show(Page.HOME));
            }
            case STORE -> {
                if (!AkatsukiApi.signedIn()) {
                    button("Entrar", cx - 60, height - 38, 120, () -> show(Page.LOGIN));
                } else {
                    for (int i = 0; i < Math.min(7, catalog.size()); i++) {
                        JsonObject item = catalog.get(i).getAsJsonObject();
                        String code = item.get("code").getAsString();
                        String name = item.get("name").getAsString();
                        long price = item.get("price").getAsLong();
                        button(name + " • " + price + " AKTSK", cx - 140, 76 + i * 27, 280, () -> buy(code));
                    }
                    button("Atualizar", cx - 105, height - 38, 100, this::loadStore);
                    button("Voltar", cx + 5, height - 38, 100, () -> show(Page.HOME));
                }
            }
            case INVENTORY -> {
                if (!AkatsukiApi.signedIn()) {
                    button("Entrar", cx - 60, height - 38, 120, () -> show(Page.LOGIN));
                } else {
                    for (int i = 0; i < Math.min(7, inventory.size()); i++) {
                        JsonObject row = inventory.get(i).getAsJsonObject();
                        JsonObject item = row.has("ak_cosmetics") && row.get("ak_cosmetics").isJsonObject() ? row.getAsJsonObject("ak_cosmetics") : row;
                        if (!item.has("code")) continue;
                        String code = item.get("code").getAsString();
                        String name = item.has("name") ? item.get("name").getAsString() : code;
                        button("Equipar • " + name, cx - 135, 76 + i * 27, 270, () -> equip(code));
                    }
                    button("Atualizar", cx - 105, height - 38, 100, this::loadInventory);
                    button("Voltar", cx + 5, height - 38, 100, () -> show(Page.HOME));
                }
            }
        }
    }

    private void authenticate(String action) {
        String name = username.getValue().trim();
        String pass = password.getValue();
        status = "Conectando...";
        AkatsukiApi.authenticate(action, name, pass, result -> {
            if (result.has("access_token")) {
                ModConfig.accessToken = result.get("access_token").getAsString();
                ModConfig.refreshToken = result.has("refresh_token") ? result.get("refresh_token").getAsString() : "";
                ModConfig.accountUsername = result.has("username") ? result.get("username").getAsString() : name;
                ModConfig.coinBalance = result.has("balance") ? result.get("balance").getAsLong() : 0;
                ModConfig.save();
                status = action.equals("register") ? "Conta criada com sucesso." : "Login realizado.";
                show(Page.ACCOUNT);
                loadAccount();
            } else {
                status = result.has("error") ? result.get("error").getAsString() : "Falha no login.";
                clearWidgets();
                init();
            }
        });
    }

    private void loadAccount() {
        if (!AkatsukiApi.signedIn()) { show(Page.LOGIN); return; }
        AkatsukiApi.api("me", result -> {
            if (result.has("error")) status = result.get("error").getAsString();
            else {
                if (result.has("balance")) ModConfig.coinBalance = result.get("balance").getAsLong();
                if (result.has("equipped") && result.get("equipped").isJsonArray()) AkatsukiCosmetics.sync(result.getAsJsonArray("equipped"));
                if (result.has("profile") && result.get("profile").isJsonObject()) {
                    JsonObject profile = result.getAsJsonObject("profile");
                    if (profile.has("username")) ModConfig.accountUsername = profile.get("username").getAsString();
                }
                ModConfig.save();
            }
            clearWidgets();
            init();
        });
    }

    private void loadStore() {
        if (!AkatsukiApi.signedIn()) { show(Page.LOGIN); return; }
        show(Page.STORE);
        AkatsukiApi.api("catalog", result -> {
            if (result.has("items") && result.get("items").isJsonArray()) catalog = result.getAsJsonArray("items");
            else status = result.has("error") ? result.get("error").getAsString() : "Falha ao abrir loja.";
            clearWidgets();
            init();
        });
    }

    private void buy(String code) {
        JsonObject body = new JsonObject();
        body.addProperty("code", code);
        AkatsukiApi.api("buy_cosmetic", body, result -> {
            status = result.has("error") ? result.get("error").getAsString() : "Compra concluída.";
            if (result.has("balance")) ModConfig.coinBalance = result.get("balance").getAsLong();
            if (result.has("equipped") && result.get("equipped").isJsonArray()) AkatsukiCosmetics.sync(result.getAsJsonArray("equipped"));
            ModConfig.save();
            loadInventory();
        });
    }

    private void loadInventory() {
        if (!AkatsukiApi.signedIn()) { show(Page.LOGIN); return; }
        show(Page.INVENTORY);
        AkatsukiApi.api("me", result -> {
            if (result.has("purchases") && result.get("purchases").isJsonArray()) inventory = result.getAsJsonArray("purchases");
            else status = result.has("error") ? result.get("error").getAsString() : "Falha ao abrir inventário.";
            if (result.has("balance")) ModConfig.coinBalance = result.get("balance").getAsLong();
            ModConfig.save();
            clearWidgets();
            init();
        });
    }

    private void equip(String code) {
        JsonObject body = new JsonObject();
        body.addProperty("code", code);
        body.addProperty("equipped", true);
        AkatsukiApi.api("equip_cosmetic", body, result -> {
            status = result.has("error") ? result.get("error").getAsString() : "Cosmético equipado.";
            switch (code) {
                case "crown_gold" -> ModConfig.headCosmetic = "CROWN";
                case "hat_santa" -> ModConfig.headCosmetic = "SANTA";
                case "horns_dark" -> ModConfig.headCosmetic = "HORNS";
                case "pet_dog" -> ModConfig.shoulderCosmetic = "DOG";
                case "pet_dragon" -> ModConfig.shoulderCosmetic = "DRAGON";
            }
            ModConfig.save();
            clearWidgets();
            init();
        });
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int cx = width / 2;
        g.fill(cx - 175, 18, cx + 175, height - 18, 0xE9101010);
        g.fill(cx - 175, 18, cx + 175, 21, 0xFFB51F2B);
        g.drawCenteredString(font, "AKATSUKI CLIENT", cx, 30, 0xFFFF3344);
        String heading = switch (page) {
            case HOME -> "Conta e loja";
            case LOGIN -> "Entrar / Criar conta";
            case ACCOUNT -> "Minha conta";
            case STORE -> "Loja AKTSK";
            case INVENTORY -> "Inventário";
        };
        g.drawCenteredString(font, heading, cx, 50, 0xFFFFFFFF);
        if (page == Page.LOGIN) g.drawCenteredString(font, "Nickname de 3-16 caracteres; senha de 10-128.", cx, 72, 0xFFBBBBBB);
        if (page == Page.ACCOUNT) {
            g.drawCenteredString(font, "Jogador: " + ModConfig.accountUsername, cx, 80, 0xFFFFFFFF);
            g.drawCenteredString(font, "Saldo: " + ModConfig.coinBalance + " AKTSK Coin", cx, 96, 0xFFFF6670);
        }
        if (page == Page.STORE) g.drawCenteredString(font, "Saldo: " + ModConfig.coinBalance + " AKTSK Coin", cx, 62, 0xFFFF6670);
        if (page == Page.INVENTORY && inventory.isEmpty()) g.drawCenteredString(font, "Seu inventário está vazio.", cx, height / 2, 0xFFBBBBBB);
        if (!status.isBlank()) g.drawCenteredString(font, status, cx, height - 60, 0xFFBBBBBB);
        super.render(g, mouseX, mouseY, delta);
    }
}