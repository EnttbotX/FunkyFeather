package x.Entt.FunkyFeather.Core;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import x.Entt.FunkyFeather.FF;
import x.Entt.FunkyFeather.Utils.FileType;

public final class PlayerDataManager {
    private final FF plugin;
    public PlayerDataManager(FF plugin) { this.plugin = plugin; }

    public void initialize(Player player) {
        FileConfiguration data = plugin.getFH().get(FileType.DATA);
        String id = player.getUniqueId().toString();
        if (!data.contains(id)) {
            data.set(id, plugin.getFH().get(FileType.CONFIG).getInt("Feather.max-uses-per-user", 3));
            plugin.getFH().save(FileType.DATA);
        }
    }

    public int getRemainingUses(Player player) {
        return plugin.getFH().get(FileType.DATA).getInt(player.getUniqueId().toString(), 0);
    }

    public boolean hasUses(Player player) {
        return plugin.getFH().get(FileType.CONFIG).getInt("Feather.max-uses-per-user", 3) == -1 || getRemainingUses(player) > 0;
    }

    public void consume(Player player) {
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        if (config.getInt("Feather.max-uses-per-user", 3) == -1) return;
        FileConfiguration data = plugin.getFH().get(FileType.DATA);
        String id = player.getUniqueId().toString();
        data.set(id, Math.max(0, data.getInt(id) - 1));
        plugin.getFH().save(FileType.DATA);
    }
}
