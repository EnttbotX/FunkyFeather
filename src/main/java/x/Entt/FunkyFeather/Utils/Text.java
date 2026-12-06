package x.Entt.FunkyFeather.Utils;

import me.clip.placeholderapi.PlaceholderAPI;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class Text {
    private Text() {}

    public static String color(String message) {
        if (message == null) return "";
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static String color(String message, Player player) {
        if (message == null) return "";
        if (player != null) {
            if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) message = PlaceholderAPI.setPlaceholders(player, message);
            message = message.replace("%player%", player.getName());
        }
        return color(message);
    }

    public static List<String> colorList(List<String> lines) {
        List<String> result = new ArrayList<>();
        for (String line : lines) result.add(color(line));
        return result;
    }

    public static void log(String message) {
        Bukkit.getConsoleSender().sendMessage(color(message));
    }
}
