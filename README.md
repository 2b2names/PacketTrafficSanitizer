# PacketTrafficSanitizer v1.0.0
**Enterprise-Grade Protocol Defense for Paper 1.21.1**

PacketTrafficSanitizer (PTS) is a low-level network security utility designed to shield Minecraft servers from protocol-based attacks. By implementing asynchronous rate-limiting and automated intrusion alerts, PTS identifies and neutralizes "Crasher Clients" and automated packet-flooding bots before they can impact the server's main-thread performance.

---

## 🛡 Security Architecture

* **Asynchronous Rate-Limiting:** Monitors incoming Packet-Per-Second (PPS) counts off-thread to ensure zero impact on TPS.
* **Intelligent Throttling:** Automatically drops malicious packet bursts from clients exceeding the safety threshold (default: 250 PPS).
* **Discord Integration:** Features a dedicated, thread-pooled Discord Webhook class for real-time security notifications with Rich Embeds.
* **Memory Efficiency:** Uses a lightweight UUID-based mapping system that self-cleans every second to maintain a minimal RAM footprint.

---

## ⌨️ Configuration

```yaml
discord:
  # Toggle remote alerts
  enabled: true
  # Your Discord channel webhook URL
  webhook-url: "[https://discord.com/api/webhooks/ID/TOKEN](https://discord.com/api/webhooks/ID/TOKEN)"
  # Threshold to trigger a Discord notification
  alert-threshold: 250