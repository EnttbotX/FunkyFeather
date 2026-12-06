package x.Entt.FunkyFeather.Utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import x.Entt.FunkyFeather.FF;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;

public class Updater {
    private final JavaPlugin plugin;
    private final int resourceId;
    private volatile String latestVersion;
    private volatile boolean checked;

    public Updater(JavaPlugin plugin, int resourceId) { this.plugin = plugin; this.resourceId = resourceId; }

    public void checkAsync() {
        CompletableFuture.supplyAsync(this::fetchLatestVersion).thenAccept(version -> {
            if (!plugin.isEnabled()) return;
            latestVersion = version;
            checked = true;
            if (version != null && isUpdateAvailable()) {
                plugin.getLogger().info("A new version is available: " + version + " - " + getResourceURL());
                Bukkit.getScheduler().runTask(plugin, () -> {
                    FileConfiguration config = ((FF) plugin).getFH().get(x.Entt.FunkyFeather.Utils.FileType.CONFIG);
                    if (!config.getBoolean("updater.enabled")) return;
                    String permission = config.getString("updater.advert-permission", "ff.updater.notify");
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        if (!player.hasPermission(permission)) continue;
                        player.sendMessage(Text.color("&2======== " + x.Entt.FunkyFeather.FF.prefix + "&2&l========"));
                        player.sendMessage(Text.color("&eNew Update Available!"));
                        player.sendMessage(Text.color("&eVersion: &f" + plugin.getDescription().getVersion()));
                        player.sendMessage(Text.color("&eNew Version: &f" + version));
                        TextComponent link = new TextComponent(Text.color("&e&l[ DOWNLOAD ]"));
                        link.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, getResourceURL()));
                        player.spigot().sendMessage(link);
                        player.sendMessage(Text.color("&2======== " + x.Entt.FunkyFeather.FF.prefix + "&2&l========"));
                    }
                });
            }
        });
    }

    private String fetchLatestVersion() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL("https://api.spigotmc.org/legacy/update.php?resource=" + resourceId).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            try (InputStream input = connection.getInputStream(); Scanner scanner = new Scanner(input)) {
                return scanner.hasNext() ? scanner.next().trim() : null;
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Update check failed: " + e.getMessage());
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    public String getCachedLatestVersion() { return checked ? latestVersion : null; }
    public boolean isUpdateAvailable() { return latestVersion != null && compareVersions(plugin.getDescription().getVersion(), latestVersion) < 0; }
    public String getResourceURL() { return "https://www.spigotmc.org/resources/" + resourceId + "/"; }

    private int compareVersions(String current, String latest) {
        String[] a = current.split("[.-]");
        String[] b = latest.split("[.-]");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int av = i < a.length ? numericPart(a[i]) : 0;
            int bv = i < b.length ? numericPart(b[i]) : 0;
            if (av != bv) return Integer.compare(av, bv);
        }
        return 0;
    }

    private int numericPart(String value) {
        String digits = value.replaceAll("[^0-9].*$", "");
        try { return digits.isEmpty() ? 0 : Integer.parseInt(digits); }
        catch (NumberFormatException ignored) { return 0; }
    }
}
