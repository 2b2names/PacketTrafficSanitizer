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
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    // Changed: This now only requires the URL (1 argument)
    public DiscordNotifier(String url) {
        this.webhookUrl = url;
    }

    public void sendPacketAlert(String playerName, int pps) {
        executor.execute(() -> {
            try {
                URL url = new URL(webhookUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setDoOutput(true);
                con.setRequestProperty("Content-Type", "application/json");

                // Clean, professional JSON Rich Embed
                String json = "{"
                        + "\"embeds\": [{"
                        + "\"title\": \"Network Security Alert\","
                        + "\"color\": 15158332," // Red
                        + "\"fields\": ["
                        + "{\"name\": \"Subject\", \"value\": \"" + playerName + "\", \"inline\": true},"
                        + "{\"name\": \"Traffic Density\", \"value\": \"" + pps + " PPS\", \"inline\": true},"
                        + "{\"name\": \"Mitigation\", \"value\": \"Packet dropped by PTS Engine\", \"inline\": false}"
                        + "],"
                        + "\"footer\": {\"text\": \"Protocol Layer Protection\"}"
                        + "}]"
                        + "}";

                try (OutputStream os = con.getOutputStream()) {
                    byte[] input = json.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }
                con.getResponseCode();
            } catch (Exception ex) {
                Bukkit.getLogger().warning("[PTS] Discord sync failed: " + ex.getMessage());
            }
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}