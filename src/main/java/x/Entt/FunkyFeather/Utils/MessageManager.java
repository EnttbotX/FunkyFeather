package x.Entt.FunkyFeather.Utils;

import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import x.Entt.FunkyFeather.FF;

import java.util.List;
import java.util.Map;

public final class MessageManager {
    private final FF plugin;
    public MessageManager(FF plugin) { this.plugin = plugin; }

    public void send(CommandSender sender, String path) { send(sender, path, Map.of()); }

    public void send(CommandSender sender, String path, Map<String, String> placeholders) {
        FileConfiguration messages = plugin.getFH().get(FileType.MESSAGES);
        String key = "Messages." + path;
        String value = messages.getString(key);
        if (value == null) {
            List<String> lines = messages.getStringList(key);
            value = String.join("\n", lines);
        }
        if (value == null || value.isBlank()) return;
        value = value.replace("%prefix%", FF.prefix)
                .replace("%ff_name%", plugin.getFH().get(FileType.CONFIG).getString("Feather.Name", "Funky Feather"));
        for (Map.Entry<String, String> entry : placeholders.entrySet()) value = value.replace(entry.getKey(), entry.getValue());
        sender.sendMessage(Text.color(value, sender instanceof Player player ? player : null));
    }
}
