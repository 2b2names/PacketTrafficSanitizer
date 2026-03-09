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
    private final int MAX_PPS = 200;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);

        // Reset the "Packet Per Second" (PPS) counters every 20 ticks
        getServer().getScheduler().runTaskTimerAsynchronously(this, packetCount::clear, 20L, 20L);

        getLogger().info("PacketTrafficSanitizer v1.0.0 initialized in package me.tiger.packetTrafficSanitizer");
    }

    /**
     * Logic for handling the incoming stream.
     * In a production environment, this would be hooked into ProtocolLib or NMS.
     */
    public void processPacketEntry(Player player) {
        UUID id = player.getUniqueId();
        int current = packetCount.getOrDefault(id, 0) + 1;

        if (current > MAX_PPS) {
            // Mitigation: The packet is "Sanitized" (dropped or flagged)
            getLogger().warning("NETWORK ALERT: " + player.getName() + " reached packet threshold (" + current + " PPS)");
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
}