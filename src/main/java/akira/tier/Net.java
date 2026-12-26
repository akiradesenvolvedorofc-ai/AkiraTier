package akira.tier;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

public class Net {
    private static final String URL = "https://akiratier.desantosinouea.workers.dev";
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private static final Map<String, List<List<Integer>>> TAGS = new ConcurrentHashMap<>();
    private static final Map<String, Long> ASKED = new ConcurrentHashMap<>();
    private static String sent = "";
    private static long sentAt = 0;
    private static boolean published = false;
    private static int ticks = 0;
    public static volatile String status = "conectando...";

    public static List<List<Integer>> get(String name) {
        return TAGS.get(name.toLowerCase(Locale.ROOT));
    }

    public static void tick(Minecraft mc) {
        if (++ticks % 60 != 0 || mc.level == null || mc.player == null) return;
        long now = System.currentTimeMillis();
        publish(mc.player.getGameProfile().name(), now);
        if (!Config.others) return;
        List<String> near = new ArrayList<>();
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p != mc.player) near.add(p.getGameProfile().name());
        }
        request(near);
    }

    // busca as tags desses nicks (no maximo uma vez por minuto cada)
    public static void request(List<String> players) {
        if (!Config.others) return;
        long now = System.currentTimeMillis();
        JsonArray names = new JsonArray();
        for (String player : players) {
            String n = player.toLowerCase(Locale.ROOT);
            if (now - ASKED.getOrDefault(n, 0L) < 60_000 || names.size() >= 90) continue;
            ASKED.put(n, now);
            names.add(n);
        }
        if (names.isEmpty()) return;
        JsonObject body = new JsonObject();
        body.add("names", names);
        body.addProperty("v", 2);
        post("/get", body).thenAccept(res -> {
            if (res.statusCode() != 200) return;
            JsonObject tags = GSON.fromJson(res.body(), JsonObject.class).getAsJsonObject("tags");
            for (var element : names) {
                String n = element.getAsString();
                if (tags.has(n)) {
                    JsonArray t = tags.getAsJsonArray(n);
                    TAGS.put(n, List.of(numbers(t.get(0).getAsJsonArray()), numbers(t.get(1).getAsJsonArray())));
                } else {
                    TAGS.remove(n);
                }
            }
        }).exceptionally(e -> null);
    }

    private static List<Integer> numbers(JsonArray array) {
        List<Integer> out = new ArrayList<>();
        for (var v : array) out.add(v.getAsInt());
        return out;
    }

    private static JsonArray array(List<Integer> list) {
        JsonArray out = new JsonArray();
        if (Config.share) list.forEach(out::add);
        return out;
    }

    private static void publish(String name, long now) {
        // com compartilhar desligado, so envia "vazio" se ja tinha publicado antes
        if (!Config.share && !published) {
            status = "compartilhar desligado";
            return;
        }
        JsonArray left = array(Config.sides[0]);
        JsonArray right = array(Config.sides[1]);
        String state = name + left + right;
        if (state.equals(sent) && now - sentAt < 600_000) return;
        sent = state;
        sentAt = now;
        published = true;
        JsonObject body = new JsonObject();
        body.addProperty("name", name);
        body.addProperty("key", Config.key);
        body.add("l", left);
        body.add("r", right);
        post("/set", body).thenAccept(res -> {
            if (res.statusCode() == 200) status = "online";
            else if (res.statusCode() == 403) status = "este nick ja foi registrado";
            else {
                status = "erro " + res.statusCode();
                sent = "";
            }
        }).exceptionally(e -> {
            status = "sem conexao";
            sent = "";
            return null;
        });
    }

    private static CompletableFuture<HttpResponse<String>> post(String path, JsonObject body) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(URL + path))
                .timeout(Duration.ofSeconds(10))
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body)))
                .build();
        return HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }
}
