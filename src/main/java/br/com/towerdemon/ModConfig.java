package br.com.towerdemon;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("akatsuki-client.json");
    private static final Path LEGACY_FILE = FabricLoader.getInstance().getConfigDir().resolve("towerdemon-keybinds-advanceds.json");
    public static final List<KeybindEntry> KEYBINDS = new ArrayList<>();
    public static boolean noticesAccepted;
    public static String headCosmetic = "NONE";
    public static String shoulderCosmetic = "NONE";
    public static String accountUsername = "";
    public static String accessToken = "";
    public static String refreshToken = "";
    public static long coinBalance = 0;

    private ModConfig() {}

    public static synchronized void load() {
        Path source = Files.exists(FILE) ? FILE : LEGACY_FILE;
        if (!Files.exists(source)) return;
        try (Reader reader = Files.newBufferedReader(source)) {
            SaveData data = GSON.fromJson(reader, SaveData.class);
            if (data == null) return;

            List<KeybindEntry> loaded = new ArrayList<>();
            Set<Integer> usedKeys = new HashSet<>();
            if (data.keybinds != null) {
                for (KeybindEntry entry : data.keybinds) {
                    if (entry == null || entry.keyCode <= 0 || entry.slot < 1 || entry.slot > 9) continue;
                    if (!usedKeys.add(entry.keyCode)) continue;
                    entry.secondSlot = entry.secondSlot >= 1 && entry.secondSlot <= 9 ? entry.secondSlot : 0;
                    entry.delaySeconds = Math.max(0, Math.min(30, entry.delaySeconds));
                    entry.returnDelaySeconds = Math.max(1, Math.min(30, entry.returnDelaySeconds));
                    loaded.add(entry);
                }
            }

            KEYBINDS.clear();
            KEYBINDS.addAll(loaded);
            noticesAccepted = data.noticesAccepted;
            headCosmetic = validHead(data.headCosmetic);
            shoulderCosmetic = validShoulder(data.shoulderCosmetic);
            accountUsername = data.accountUsername == null ? "" : data.accountUsername;
            accessToken = data.accessToken == null ? "" : data.accessToken;
            refreshToken = data.refreshToken == null ? "" : data.refreshToken;
            coinBalance = Math.max(0, data.coinBalance);
        } catch (Exception e) {
            System.err.println("[AKATSUKI CLIENT] Não foi possível ler a configuração: " + e.getMessage());
        }
    }

    public static synchronized void save() {
        Path temp = null;
        try {
            Files.createDirectories(FILE.getParent());
            temp = Files.createTempFile(FILE.getParent(), "towerdemon-", ".tmp");
            SaveData data = new SaveData();
            data.keybinds = new ArrayList<>(KEYBINDS);
            data.noticesAccepted = noticesAccepted;
            data.headCosmetic = validHead(headCosmetic);
            data.shoulderCosmetic = validShoulder(shoulderCosmetic);
            data.accountUsername = accountUsername;
            data.accessToken = accessToken;
            data.refreshToken = refreshToken;
            data.coinBalance = coinBalance;

            try (Writer writer = Files.newBufferedWriter(temp)) {
                GSON.toJson(data, writer);
            }

            try {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception atomicMoveUnavailable) {
                Files.move(temp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            System.err.println("[AKATSUKI CLIENT] Não foi possível salvar a configuração: " + e.getMessage());
        } finally {
            if (temp != null) {
                try { Files.deleteIfExists(temp); } catch (Exception ignored) {}
            }
        }
    }

    private static String validHead(String value) {
        return switch (value == null ? "NONE" : value) {
            case "CROWN", "SANTA", "HORNS" -> value;
            default -> "NONE";
        };
    }

    private static String validShoulder(String value) {
        return switch (value == null ? "NONE" : value) {
            case "DOG", "DRAGON" -> value;
            default -> "NONE";
        };
    }

    private static final class SaveData {
        List<KeybindEntry> keybinds = new ArrayList<>();
        boolean noticesAccepted;
        String headCosmetic = "NONE";
        String shoulderCosmetic = "NONE";
        String accountUsername = "";
        String accessToken = "";
        String refreshToken = "";
        long coinBalance = 0;
    }
}
