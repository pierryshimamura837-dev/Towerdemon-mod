package br.com.towerdemon;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class TowerdemonScreen extends Screen {
    private enum Page { WELCOME, UPDATE_NOTICE, HOME, KEYBINDS, EDITOR, DELETE_CONFIRM, CONFIG, TERMS, RULES, COSMETICS, COMMANDS }
    private Page page;
    private KeybindEntry editing;
    private boolean waitingForKey;
    private int selectedIndex = -1;
    private int listPage = 0;
    private int slot = 1, secondSlot = 0, delay = 0, returnDelay = 1, capturedKey = -1;
    private boolean returnPrevious = false;
    private String error = "";
    private final Screen returnScreen;

    public TowerdemonScreen() { this(null); }

    public TowerdemonScreen(Screen returnScreen) {
        super(Component.literal("AKATSUKI CLIENT"));
        this.returnScreen = returnScreen;
        page = ModConfig.noticesAccepted ? Page.HOME : Page.WELCOME;
    }

    private void go(Page next) { page = next; waitingForKey = false; error = ""; clearWidgets(); init(); }
    private void add(String text, int x, int y, int w, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
    }
    @Override protected void init() {
        int cx = width / 2;
        add("X", cx + 145, 25, 22, () -> {
            if (page == Page.HOME || page == Page.WELCOME || page == Page.UPDATE_NOTICE) onClose();
            else if (page == Page.TERMS || page == Page.RULES) go(Page.CONFIG);
            else if (page == Page.COSMETICS || page == Page.CONFIG) go(Page.HOME);
            else if (page == Page.EDITOR || page == Page.DELETE_CONFIRM) go(Page.KEYBINDS);
            else go(Page.HOME);
        });
        switch (page) {
            case WELCOME -> add("Concordar", cx - 70, height / 2 + 42, 140, () -> go(Page.UPDATE_NOTICE));
            case UPDATE_NOTICE -> add("ok obrigada:D", cx - 75, height / 2 + 55, 150, () -> { ModConfig.noticesAccepted = true; ModConfig.save(); go(Page.HOME); });
            case HOME -> {
                add("Keybinds", cx - 100, height / 2 - 40, 200, () -> go(Page.KEYBINDS));
                add("Cosméticos locais", cx - 100, height / 2 - 10, 200, () -> go(Page.COSMETICS));
                add("Conta / Loja AKTSK", cx - 100, height / 2 + 20, 200, () -> minecraft.setScreen(new AkatsukiPortalScreen()));
                add("Comandos", cx - 100, height / 2 + 50, 200, () -> go(Page.COMMANDS));
                add("Escudo GIF", cx - 100, height / 2 + 80, 200, () -> minecraft.setScreen(new AkatsukiShieldScreen()));
                add("Configurações", cx - 100, height / 2 + 110, 200, () -> go(Page.CONFIG));
                add("Fechar", cx - 100, height / 2 + 140, 200, this::onClose);
            }
            case KEYBINDS -> {
                add("＋ Criar Keybind", cx - 100, 42, 200, () -> startNew());
                int start = listPage * 5;
                for (int i = start; i < Math.min(ModConfig.KEYBINDS.size(), start + 5); i++) {
                    final int index = i;
                    KeybindEntry e = ModConfig.KEYBINDS.get(i);
                    int y = 82 + (i - start) * 28;
                    add(TowerdemonClient.keyName(e.keyCode) + "  →  slot " + e.slot, cx - 145, y, 170, () -> edit(index));
                    add("✎", cx + 30, y, 35, () -> edit(index));
                    add("Excluir", cx + 70, y, 75, () -> { selectedIndex = index; go(Page.DELETE_CONFIRM); });
                }
                add("‹", cx - 90, height - 35, 40, () -> { if (listPage > 0) { listPage--; go(Page.KEYBINDS); } });
                add("›", cx - 45, height - 35, 40, () -> { if ((listPage + 1) * 5 < ModConfig.KEYBINDS.size()) { listPage++; go(Page.KEYBINDS); } });
                add("Voltar", cx + 15, height - 35, 90, () -> go(Page.HOME));
            }
            case EDITOR -> {
                add(waitingForKey ? "Pressione uma tecla..." : "Tecla: " + TowerdemonClient.keyName(capturedKey), cx - 110, 62, 220, () -> waitingForKey = true);
                add("Slot −", cx - 105, 103, 75, () -> { slot = Math.max(1, slot - 1); go(Page.EDITOR); });
                add("Slot +", cx + 30, 103, 75, () -> { slot = Math.min(9, slot + 1); go(Page.EDITOR); });
                add("2ª ação: " + (secondSlot == 0 ? "NÃO" : "slot " + secondSlot), cx - 110, 135, 145, () -> { secondSlot = secondSlot == 0 ? 1 : 0; go(Page.EDITOR); });
                if (secondSlot > 0) {
                    add("2º slot −", cx + 40, 135, 55, () -> { secondSlot = Math.max(1, secondSlot - 1); go(Page.EDITOR); });
                    add("2º slot +", cx + 98, 135, 55, () -> { secondSlot = Math.min(9, secondSlot + 1); go(Page.EDITOR); });
                    add("Atraso −", cx - 105, 166, 75, () -> { delay = Math.max(0, delay - 1); go(Page.EDITOR); });
                    add("Atraso +", cx + 70, 166, 75, () -> { delay = Math.min(30, delay + 1); go(Page.EDITOR); });
                }
                add("Voltar ao slot anterior: " + (returnPrevious ? "SIM" : "NÃO"), cx - 115, secondSlot > 0 ? 200 : 170, 230, () -> { returnPrevious = !returnPrevious; go(Page.EDITOR); });
                if (returnPrevious) {
                    int ry = secondSlot > 0 ? 232 : 202;
                    add("Retorno −", cx - 105, ry, 75, () -> { returnDelay = Math.max(1, returnDelay - 1); go(Page.EDITOR); });
                    add("Retorno +", cx + 70, ry, 75, () -> { returnDelay = Math.min(30, returnDelay + 1); go(Page.EDITOR); });
                }
                add("Salvar", cx - 105, height - 42, 100, this::saveEntry);
                add("Cancelar", cx + 5, height - 42, 100, () -> go(Page.KEYBINDS));
            }
            case DELETE_CONFIRM -> {
                add("Confirmar", cx - 105, height / 2 + 25, 100, () -> { if (selectedIndex >= 0 && selectedIndex < ModConfig.KEYBINDS.size()) ModConfig.KEYBINDS.remove(selectedIndex); ModConfig.save(); go(Page.KEYBINDS); });
                add("Cancelar", cx + 5, height / 2 + 25, 100, () -> go(Page.KEYBINDS));
            }
            case CONFIG -> {
                add("Termos  ▤", cx - 100, height / 2 - 35, 200, () -> go(Page.TERMS));
                add("Regras  ▤", cx - 100, height / 2 - 5, 200, () -> go(Page.RULES));
                add("Voltar", cx - 100, height / 2 + 45, 200, () -> go(Page.HOME));
            }
            case COSMETICS -> {
                add("Cabeça: " + headLabel(), cx - 130, height / 2 - 30, 260, () -> { cycleHead(); ModConfig.save(); go(Page.COSMETICS); });
                add("Ombro direito: " + shoulderLabel(), cx - 130, height / 2 + 2, 260, () -> { cycleShoulder(); ModConfig.save(); go(Page.COSMETICS); });
                add("Voltar", cx - 55, height - 35, 110, () -> go(Page.HOME));
            }
            case TERMS, RULES -> add("Fechar", cx - 55, height - 35, 110, () -> go(Page.CONFIG));
            case COMMANDS -> add("Voltar", cx - 55, height - 35, 110, () -> go(Page.HOME));
        }
    }

    private static String headLabel() {
        return switch (ModConfig.headCosmetic) {
            case "CROWN" -> "Coroa 3D";
            case "SANTA" -> "Gorro 3D";
            case "HORNS" -> "Chifres 3D";
            default -> "Desativado";
        };
    }
    private static String shoulderLabel() {
        return switch (ModConfig.shoulderCosmetic) {
            case "DOG" -> "Cachorrinho 3D";
            case "DRAGON" -> "Dragão 3D";
            default -> "Desativado";
        };
    }
    private static void cycleHead() {
        ModConfig.headCosmetic = switch (ModConfig.headCosmetic) {
            case "NONE" -> "CROWN";
            case "CROWN" -> "SANTA";
            case "SANTA" -> "HORNS";
            default -> "NONE";
        };
    }
    private static void cycleShoulder() {
        ModConfig.shoulderCosmetic = switch (ModConfig.shoulderCosmetic) {
            case "NONE" -> "DOG";
            case "DOG" -> "DRAGON";
            default -> "NONE";
        };
    }

    private void startNew() {
        editing = null; capturedKey = -1; slot = 1; secondSlot = 0; delay = 0; returnDelay = 1; returnPrevious = false; go(Page.EDITOR);
    }
    private void edit(int index) {
        editing = ModConfig.KEYBINDS.get(index); capturedKey = editing.keyCode; slot = editing.slot; secondSlot = editing.secondSlot;
        delay = editing.delaySeconds; returnPrevious = editing.returnToPrevious; returnDelay = Math.max(1, editing.returnDelaySeconds);
        go(Page.EDITOR);
    }
    private void saveEntry() {
        if (capturedKey < 0) { error = "Escolha uma tecla primeiro."; return; }
        if (TowerdemonClient.keyInUse(capturedKey, editing)) { error = "Essa tecla já está configurada."; return; }
        KeybindEntry value = new KeybindEntry(capturedKey, slot, secondSlot, delay, returnPrevious, returnDelay);
        if (editing == null) ModConfig.KEYBINDS.add(value);
        else { int index = ModConfig.KEYBINDS.indexOf(editing); if (index >= 0) ModConfig.KEYBINDS.set(index, value); }
        ModConfig.save(); go(Page.KEYBINDS);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (page == Page.EDITOR && waitingForKey) {
            if (key == GLFW.GLFW_KEY_ESCAPE) { waitingForKey = false; return true; }
            capturedKey = key; waitingForKey = false; error = ""; go(Page.EDITOR); return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override public void onClose() { ModConfig.save(); minecraft.setScreen(returnScreen); }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int cx = width / 2;
        g.fill(cx - 175, 18, cx + 175, height - 18, 0xE9101010);
        g.fill(cx - 175, 18, cx + 175, 21, 0xFFB51F2B);
        g.drawCenteredString(font, "AKATSUKI CLIENT", cx, 30, 0xFFFF3344);
        String subtitle = switch (page) {
            case WELCOME -> "Antes de começar";
            case UPDATE_NOTICE -> "Aviso de atualização";
            case HOME -> "KEYBINDS ADVANCEDS";
            case KEYBINDS -> "Suas Keybinds";
            case EDITOR -> "Editor de Keybind";
            case DELETE_CONFIRM -> "Confirmar exclusão";
            case CONFIG -> "Configurações";
            case TERMS -> "Termos";
            case RULES -> "Regras";
            case COSMETICS -> "Cosméticos";
            case COMMANDS -> "Comandos AKATSUKI";
        };
        g.drawCenteredString(font, subtitle, cx, 48, 0xFFFFFFFF);
        switch (page) {
            case WELCOME -> {
                g.drawCenteredString(font, "Para usar este mod deixe as ações", cx, height / 2 - 20, 0xFFFFFFFF);
                g.drawCenteredString(font, "em uma tecla que não use para as daqui funcionar", cx, height / 2 - 7, 0xFFFFFFFF);
            }
            case UPDATE_NOTICE -> {
                g.drawCenteredString(font, "Se você quiser receber a nova versão do mod", cx, height / 2 - 30, 0xFFFFFFFF);
                g.drawCenteredString(font, "chame o dono no Discord: towerdemonisback", cx, height / 2 - 17, 0xFFFFFFFF);
                g.drawCenteredString(font, "e avise que quer receber quando lançar.", cx, height / 2 - 4, 0xFFFFFFFF);
            }
            case KEYBINDS -> { if (ModConfig.KEYBINDS.isEmpty()) g.drawCenteredString(font, "Nenhuma Keybind criada ainda.", cx, height / 2, 0xFFBBBBBB); }
            case EDITOR -> {
                g.drawCenteredString(font, "Slot principal: " + slot + "   |   2ª ação: " + (secondSlot == 0 ? "desativada" : "slot " + secondSlot), cx, 88, 0xFFBBBBBB);
                if (secondSlot > 0) g.drawCenteredString(font, "Atraso entre ações: " + delay + "s", cx, 151, 0xFFBBBBBB);
                if (returnPrevious) g.drawCenteredString(font, "Tempo para voltar: " + returnDelay + "s", cx, secondSlot > 0 ? 217 : 187, 0xFFBBBBBB);
                if (error.length() > 0) g.drawCenteredString(font, error, cx, height - 67, 0xFFFF5555);
            }
            case DELETE_CONFIRM -> g.drawCenteredString(font, "Tem certeza que deseja excluir esta Keybind?", cx, height / 2 - 5, 0xFFFFFFFF);
            case CONFIG -> {
                g.drawCenteredString(font, "AKATSUKI CLIENT • desenvolvido por TowerDemon", cx, 78, 0xFFFFFFFF);
                g.drawCenteredString(font, "O melhor Player PvP spearmace do Brasil foi pensado", cx, 94, 0xFFDDDDDD);
                g.drawCenteredString(font, "em quem joga PvP e se atrapalha na hora das Keybind!!", cx, 108, 0xFFDDDDDD);
                g.drawCenteredString(font, "Agora você consegue personalizar elas!!", cx, 122, 0xFFDDDDDD);
                g.drawCenteredString(font, "Lembre-se este mod não é cheats ou macro.", cx, 136, 0xFFFF6670);
                g.drawCenteredString(font, "AKATSUKI CLIENT • Fabric 1.21.11", cx, 158, 0xFFAAAAAA);
                g.drawCenteredString(font, "Termos e Regras", cx, height / 2 - 52, 0xFFFF6670);
            }
            case TERMS -> {
                String[] lines = {"Towerdemon keybinds advanceds — Termos", "Modificação client-side para uso pessoal.", "O usuário é responsável por respeitar as regras", "do servidor em que estiver jogando.", "O mod não garante compatibilidade com outros mods.", "As configurações ficam na pasta config do Minecraft.", "Não redistribua versões modificadas como oficiais."};
                for (int i=0;i<lines.length;i++) g.drawCenteredString(font, lines[i], cx, 78+i*18, 0xFFDDDDDD);
            }
            case RULES -> {
                String[] lines = {"Regras de uso", "Não use o mod para explorar falhas ou prejudicar", "outros jogadores. Não anuncie o mod como cheat.", "Não use recursos que violem as regras do servidor.", "Keybinds de troca de slot podem ser proibidas", "por alguns servidores: confira as regras locais."};
                for (int i=0;i<lines.length;i++) g.drawCenteredString(font, lines[i], cx, 85+i*19, 0xFFDDDDDD);
            }
            case COSMETICS -> {
                g.drawCenteredString(font, "Escolha seus acessórios 3D locais.", cx, height / 2 - 58, 0xFFDDDDDD);
                g.drawCenteredString(font, "Somente você vê os acessórios do seu personagem.", cx, height / 2 + 34, 0xFFAAAAAA);
                g.drawCenteredString(font, "As escolhas ficam salvas nas configurações.", cx, height / 2 + 48, 0xFFAAAAAA);
            }
            case COMMANDS -> {
                String[] lines = {
                    "/ak help - lista de comandos",
                    "/ak conta - abrir conta, loja e inventário",
                    "/ak coins set <jogador> <saldo> - Owner",
                    "/ak coins add <jogador> <quantia> - Owner",
                    "/ak coins remove <jogador> <quantia> - Owner",
                    "/ak role set <jogador> <cargo> - Owner",
                    "/ak role remove <jogador> - Owner",
                    "/ak tag set <jogador> <tag> <cor> - Owner",
                    "/ak tag remove <jogador> <tag> - Owner",
                    "/ak ban <jogador> <motivo> - Owner",
                    "/ak unban <jogador> - Owner",
                    "As permissões são verificadas no Supabase."
                };
                for (int i = 0; i < lines.length; i++) g.drawCenteredString(font, lines[i], cx, 78 + i * 20, 0xFFDDDDDD);
            }
            default -> {}
        }
        super.render(g, mouseX, mouseY, delta);
    }
}
