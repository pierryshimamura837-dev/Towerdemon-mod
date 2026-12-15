package br.com.towerdemon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("towerdemon-keybinds-advanceds.json");
    public static final List<KeybindEntry> KEYBINDS = new ArrayList<>();
    public static boolean noticesAccepted;
    public static String headCosmetic = "NONE";
    public static String shoulderCosmetic = "NONE";
    private ModConfig() {}
    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE)) {
            SaveData data = GSON.fromJson(reader, SaveData.class);
            if (data != null) { KEYBINDS.clear(); if (data.keybinds != null) KEYBINDS.addAll(data.keybinds); noticesAccepted = data.noticesAccepted; headCosmetic = data.headCosmetic == null ? "NONE" : data.headCosmetic; shoulderCosmetic = data.shoulderCosmetic == null ? "NONE" : data.shoulderCosmetic; }
        } catch (Exception e) { System.err.println("[Towerdemon] Não foi possível ler a configuração: " + e.getMessage()); }
    }
    public static void save() {
        try { Files.createDirectories(FILE.getParent()); try (Writer writer = Files.newBufferedWriter(FILE)) { SaveData data = new SaveData(); data.keybinds = KEYBINDS; data.noticesAccepted = noticesAccepted; data.headCosmetic = headCosmetic; data.shoulderCosmetic = shoulderCosmetic; GSON.toJson(data, writer); } }
        catch (Exception e) { System.err.println("[Towerdemon] Não foi possível salvar a configuração: " + e.getMessage()); }
    }
    private static final class SaveData { List<KeybindEntry> keybinds = new ArrayList<>(); boolean noticesAccepted; String headCosmetic = "NONE"; String shoulderCosmetic = "NONE"; }
}
