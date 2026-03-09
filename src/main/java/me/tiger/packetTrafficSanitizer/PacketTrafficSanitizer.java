package me.tiger.packetTrafficSanitizer;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PacketTrafficSanitizer extends JavaPlugin implements Listener {

    private final Map<UUID, Integer> packetCount = new HashMap<>();
    private DiscordNotifier discord;
    private int maxPps;

    @Override
    public void onEnable() {
        // 1. Initialize Configuration
        saveDefaultConfig();
        this.maxPps = getConfig().getInt("discord.alert-threshold", 250);

        // 2. Setup Discord Webhook if enabled
        String webhookUrl = getConfig().getString("discord.webhook-url");
        if (getConfig().getBoolean("discord.enabled") && webhookUrl != null && !webhookUrl.isEmpty()) {
            this.discord = new DiscordNotifier(webhookUrl);
        }

        // 3. Register Events & Async Cleanup Task
        getServer().getPluginManager().registerEvents(this, this);

        // Resets the PPS map every 1 second (20 ticks) asynchronously
        getServer().getScheduler().runTaskTimerAsynchronously(this, packetCount::clear, 20L, 20L);

        getLogger().info("PacketTrafficSanitizer v1.0.0 (Secure Edition) Enabled.");
    }

    /**
     * Logic for processing packet frequency.
     * Call this method from your Packet Listener (NMS/ProtocolLib).
     */
    public void processPacketEntry(Player player) {
        UUID id = player.getUniqueId();
        int current = packetCount.getOrDefault(id, 0) + 1;

        // Trigger Discord Alert exactly when the threshold is hit
        if (current == maxPps && discord != null) {
            discord.sendPacketAlert(player.getName(), current);
        }

        packetCount.put(id, current);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        packetCount.put(e.getPlayer().getUniqueId(), 0);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        packetCount.remove(e.getPlayer().getUniqueId());
    }

    @Override
    public void onDisable() {
        if (discord != null) {
            discord.shutdown();
        }
    }
}