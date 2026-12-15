package br.com.towerdemon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.awt.Desktop;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

public final class AkatsukiShieldScreen extends Screen {
    private String status = "Importe um GIF para gerar um pacote de escudo animado.";
    private boolean busy = false;

    public AkatsukiShieldScreen() { super(Component.literal("AKATSUKI CLIENT • Escudo GIF")); }

    private void button(String label, int x, int y, int width, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, width, 20).build());
    }

    @Override protected void init() {
        int cx = width / 2;
        button("X", cx + 145, 24, 22, this::onClose);
        button(busy ? "Importando..." : "Selecionar GIF", cx - 100, height / 2 - 25, 200, this::chooseGif);
        button("Abrir pasta do pacote", cx - 100, height / 2 + 5, 200, this::openFolder);
        button("Voltar", cx - 55, height / 2 + 42, 110, this::onClose);
    }

    private void chooseGif() {
        if (busy) return;
        FileDialog dialog = new FileDialog((Frame) null, "Selecione o GIF do escudo", FileDialog.LOAD);
        dialog.setFilenameFilter((dir, name) -> name.toLowerCase().endsWith(".gif"));
        dialog.setVisible(true);
        String selected = dialog.getFile();
        if (selected == null) return;
        File directory = new File(dialog.getDirectory());
        Path gif = new File(directory, selected).toPath();
        busy = true;
        status = "Convertendo GIF...";
        clearWidgets();
        init();
        CompletableFuture.supplyAsync(() -> {
            try { return AkatsukiGifImporter.importGif(gif); }
            catch (Exception error) { return "Erro: " + error.getMessage(); }
        }).thenAccept(message -> Minecraft.getInstance().execute(() -> {
            busy = false;
            status = message;
            clearWidgets();
            init();
        }));
    }

    private void openFolder() {
        try {
            java.nio.file.Files.createDirectories(AkatsukiGifImporter.getPackPath());
            Desktop.getDesktop().open(AkatsukiGifImporter.getPackPath().toFile());
        } catch (Exception error) {
            status = "Não foi possível abrir a pasta: " + error.getMessage();
        }
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        int cx = width / 2;
        g.fill(cx - 175, 18, cx + 175, height - 18, 0xE9101010);
        g.fill(cx - 175, 18, cx + 175, 21, 0xFFB51F2B);
        g.drawCenteredString(font, "AKATSUKI CLIENT", cx, 30, 0xFFFF3344);
        g.drawCenteredString(font, "Importador de escudo animado", cx, 55, 0xFFFFFFFF);
        g.drawCenteredString(font, "GIF • até 40 quadros • máximo 20 MB", cx, 75, 0xFFBBBBBB);
        g.drawCenteredString(font, status, cx, height - 62, 0xFFFF6670);
        g.drawCenteredString(font, "Depois, ative o pacote em Opções > Pacotes de recursos", cx, height - 45, 0xFFAAAAAA);
        super.render(g, mouseX, mouseY, delta);
    }
}