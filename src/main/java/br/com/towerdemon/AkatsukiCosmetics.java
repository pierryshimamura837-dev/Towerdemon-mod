package br.com.towerdemon;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** Maps owned/equipped catalog identifiers to the client renderer's built-in cosmetic slots. */
public final class AkatsukiCosmetics {
    private AkatsukiCosmetics() {}

    public static void sync(JsonArray equipped) {
        ModConfig.headCosmetic = "NONE";
        ModConfig.shoulderCosmetic = "NONE";
        for (int i = 0; i < equipped.size(); i++) {
            JsonObject row = equipped.get(i).getAsJsonObject();
            JsonObject item = row.has("ak_cosmetics") && row.get("ak_cosmetics").isJsonObject()
                ? row.getAsJsonObject("ak_cosmetics") : row;
            if (!item.has("code")) continue;
            apply(item.get("code").getAsString(), true);
        }
        ModConfig.save();
    }

    public static void apply(String code, boolean enabled) {
        switch (code) {
            case "crown_gold" -> ModConfig.headCosmetic = enabled ? "CROWN" : "NONE";
            case "hat_santa" -> ModConfig.headCosmetic = enabled ? "SANTA" : "NONE";
            case "horns_dark" -> ModConfig.headCosmetic = enabled ? "HORNS" : "NONE";
            case "pet_dog" -> ModConfig.shoulderCosmetic = enabled ? "DOG" : "NONE";
            case "pet_dragon" -> ModConfig.shoulderCosmetic = enabled ? "DRAGON" : "NONE";
        }
    }
}