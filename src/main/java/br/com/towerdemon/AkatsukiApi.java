package br.com.towerdemon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.function.Consumer;

/** Public-key-only client for the AKATSUKI Supabase Edge Functions. */
public final class AkatsukiApi {
    public static final String BASE_URL = "https://exekkbxjjadctzzarlfn.supabase.co";
    private static final String PUBLIC_KEY = "sb_publishable_3i_mjvzwYjvDJeYK4oHM1g_JB01Jdhv";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(12)).build();

    private AkatsukiApi() {}

    public static void authenticate(String action, String username, String password, Consumer<JsonObject> callback) {
        JsonObject body = new JsonObject();
        body.addProperty("action", action);
        body.addProperty("username", username);
        body.addProperty("password", password);
        post("/functions/v1/akatsuki-auth", body, false, callback);
    }

    public static void api(String action, JsonObject values, Consumer<JsonObject> callback) {
        JsonObject body = values == null ? new JsonObject() : values.deepCopy();
        body.addProperty("action", action);
        post("/functions/v1/akatsuki-api", body, true, callback);
    }

    public static void api(String action, Consumer<JsonObject> callback) {
        api(action, new JsonObject(), callback);
    }

    public static void refresh(Consumer<JsonObject> callback) {
        if (ModConfig.refreshToken == null || ModConfig.refreshToken.isBlank()) {
            callback.accept(error("Session expired. Sign in again."));
            return;
        }
        JsonObject body = new JsonObject();
        body.addProperty("refresh_token", ModConfig.refreshToken);
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "/auth/v1/token?grant_type=refresh_token"))
            .timeout(Duration.ofSeconds(20))
            .header("apikey", PUBLIC_KEY)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8)).build();
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            JsonObject result = parse(response.body());
            if (response.statusCode() >= 200 && response.statusCode() < 300 && result.has("access_token")) {
                ModConfig.accessToken = result.get("access_token").getAsString();
                if (result.has("refresh_token")) ModConfig.refreshToken = result.get("refresh_token").getAsString();
                ModConfig.save();
            } else if (response.statusCode() == 400 || response.statusCode() == 401) {
                ModConfig.accessToken = "";
                ModConfig.refreshToken = "";
                ModConfig.accountUsername = "";
                ModConfig.save();
            }
            Minecraft.getInstance().execute(() -> callback.accept(result));
        }).exceptionally(error -> {
            Minecraft.getInstance().execute(() -> callback.accept(error(error.getMessage())));
            return null;
        });
    }

    private static void post(String path, JsonObject body, boolean authenticated, Consumer<JsonObject> callback) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL + path))
            .timeout(Duration.ofSeconds(20))
            .header("apikey", PUBLIC_KEY)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8));
        if (authenticated && ModConfig.accessToken != null && !ModConfig.accessToken.isBlank()) {
            builder.header("Authorization", "Bearer " + ModConfig.accessToken);
        }
        HTTP.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString()).thenAccept(response -> {
            JsonObject result = parse(response.body());
            if (response.statusCode() == 401 && authenticated && !ModConfig.refreshToken.isBlank()) {
                refresh(refreshed -> {
                    if (refreshed.has("access_token")) post(path, body, true, callback);
                    else callback.accept(error("Session expired. Sign in again."));
                });
                return;
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                if (!result.has("error")) result.addProperty("error", "Request failed: " + response.statusCode());
            }
            Minecraft.getInstance().execute(() -> callback.accept(result));
        }).exceptionally(error -> {
            Minecraft.getInstance().execute(() -> callback.accept(error(error.getMessage())));
            return null;
        });
    }

    private static JsonObject parse(String raw) {
        try {
            var element = JsonParser.parseString(raw);
            return element.isJsonObject() ? element.getAsJsonObject() : error("Unexpected server response");
        } catch (Exception ignored) {
            return error("Invalid server response");
        }
    }

    private static JsonObject error(String message) {
        JsonObject result = new JsonObject();
        result.addProperty("error", message == null ? "Network error" : message);
        return result;
    }

    public static boolean signedIn() {
        return ModConfig.accessToken != null && !ModConfig.accessToken.isBlank();
    }
}
