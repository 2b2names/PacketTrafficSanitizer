package me.tiger.packetTrafficSanitizer;

import org.bukkit.Bukkit;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DiscordNotifier {

    private final String webhookUrl;
    private final String serverName;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public DiscordNotifier(String url, String server) {
        this.webhookUrl = url;
        this.serverName = server;
    }

    public void sendPacketAlert(String playerName, int pps) {
        executor.execute(() -> {
            try {
                URL url = new URL(webhookUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setDoOutput(true);
                con.setRequestProperty("Content-Type", "application/json");

                String json = "{"
                        + "\"embeds\": [{"
                        + "\"title\": \"Network Security Alert\","
                        + "\"color\": 16711680," // Red
                        + "\"fields\": ["
                        + "{\"name\": \"Server\", \"value\": \"" + serverName + "\", \"inline\": true},"
                        + "{\"name\": \"Player\", \"value\": \"" + playerName + "\", \"inline\": true},"
                        + "{\"name\": \"Packet Load\", \"value\": \"" + pps + " PPS\", \"inline\": false},"
                        + "{\"name\": \"Status\", \"value\": \"Traffic Throttled\", \"inline\": false}"
                        + "],"
                        + "\"footer\": {\"text\": \"PacketTrafficSanitizer v1.0.0\"}"
                        + "}]"
                        + "}";

                try (OutputStream os = con.getOutputStream()) {
                    byte[] input = json.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                con.getResponseCode();
            } catch (Exception ex) {
                Bukkit.getLogger().warning("[PTS] Discord webhook failed: " + ex.getMessage());
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}