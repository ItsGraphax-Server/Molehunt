package de.itsgraphax.molehunt.game;

import com.destroystokyo.paper.profile.ProfileProperty;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GameUtils {
    public static void resetPlayer(Player player) {
        player.setHealth(20);
        player.setFoodLevel(20);
        player.setSaturation(6);
        player.setExp(0);
        player.setLevel(0);
        player.getInventory().clear();

        var it = Bukkit.advancementIterator();
        while (it.hasNext()) {
            var advancement = it.next();
            var prog = player.getAdvancementProgress(advancement);

            for (var crit : prog.getAwardedCriteria()) {
                prog.revokeCriteria(crit);
            }
        }
    }


    // Code stolen from https://github.com/SimpleMineCode/skin-changer
    private static final String PROFILE_URL = "https://api.mojang.com/users/profiles/minecraft/";
    private static final String SKIN_URL = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";
    private static final Map<UUID, ProfileProperty> cache = new HashMap<>();

    public static ProfileProperty getTextureProperty(UUID targetUuid) {
        if (cache.containsKey(targetUuid))
            return cache.get(targetUuid);

        final String skinResponse = makeRequest(SKIN_URL.formatted(targetUuid));
        final JsonObject skinObject = JsonParser.parseString(skinResponse).getAsJsonObject().get("properties").getAsJsonArray().get(0).getAsJsonObject();
        final String value = skinObject.get("value").getAsString();
        final String signature = skinObject.get("signature").getAsString();
        final ProfileProperty profileProperty = new ProfileProperty("textures", value, signature);

        cache.put(targetUuid, profileProperty);

        return profileProperty;
    }

    private static String makeRequest(String url) {
        try (final HttpClient client = HttpClient.newBuilder().build()) {
            final HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).build();
            final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
