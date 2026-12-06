package x.Entt.FunkyFeather.Events;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import x.Entt.FunkyFeather.Core.FeatherManager;
import x.Entt.FunkyFeather.Core.PlayerDataManager;
import x.Entt.FunkyFeather.FF;
import x.Entt.FunkyFeather.Utils.FileType;
import x.Entt.FunkyFeather.Utils.InvHandler;
import x.Entt.FunkyFeather.Utils.MessageManager;
import x.Entt.FunkyFeather.Utils.Text;

import java.util.Arrays;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Events implements Listener {
    private final FF plugin;
    private final FeatherManager feathers;
    private final PlayerDataManager playerData;
    private final MessageManager messages;
    private final Set<UUID> respawnEligible = new HashSet<>();

    public Events(FF plugin) {
        this.plugin = plugin;
        this.feathers = new FeatherManager(plugin);
        this.playerData = new PlayerDataManager(plugin);
        this.messages = new MessageManager(plugin);
        for (Player player : plugin.getServer().getOnlinePlayers()) playerData.initialize(player);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        playerData.initialize(player);
        notifyUpdate(player);
    }

    private void notifyUpdate(Player player) {
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        String permission = config.getString("updater.advert-permission", "ff.updater.notify");
        if (!config.getBoolean("updater.enabled") || permission == null || !player.hasPermission(permission)) return;
        String latest = plugin.getUpdater().getCachedLatestVersion();
        if (latest == null || !plugin.getUpdater().isUpdateAvailable()) return;

        player.sendMessage(Text.color(""));
        player.sendMessage(Text.color("&2======== " + FF.prefix + "&2&l========"));
        player.sendMessage(Text.color("&eNew Update Available!"));
        player.sendMessage(Text.color("&eVersion: &f" + plugin.getDescription().getVersion()));
        player.sendMessage(Text.color("&eNew Version: &f" + latest));
        TextComponent link = new TextComponent(Text.color("&e&l[ DOWNLOAD ]"));
        link.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, plugin.getUpdater().getResourceURL()));
        player.spigot().sendMessage(link);
        player.sendMessage(Text.color("&2======== " + FF.prefix + "&2&l========"));
        player.sendMessage(Text.color(""));
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!player.hasPermission("ff.keep")) return;

        ItemStack feather = findFeather(player);
        if (feather == null || !consumeFeather(player, feather)) return;

        respawnEligible.add(player.getUniqueId());
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
        event.setDroppedExp(0);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        if (respawnEligible.remove(player.getUniqueId()) && player.hasPermission("ff.keep") && config.getBoolean("respawn-zone.enabled") && config.contains("respawn-zone.world")) {
            String worldName = config.getString("respawn-zone.world");
            World world = worldName == null ? null : Bukkit.getWorld(worldName);
            if (world != null) {
                Location location = new Location(world,
                        config.getDouble("respawn-zone.x"), config.getDouble("respawn-zone.y"), config.getDouble("respawn-zone.z"),
                        (float) config.getDouble("respawn-zone.yaw"), (float) config.getDouble("respawn-zone.pitch"));
                event.setRespawnLocation(location);
            }
        }
        Bukkit.getScheduler().runTask(plugin, () -> restorePlayerInventory(player));
    }

    private void restorePlayerInventory(Player player) {
        InvHandler handler = InvHandler.getInstance();
        if (handler.hasInventorySaved(player)) player.getInventory().setContents(handler.loadInventory(player));
        if (handler.hasArmorSaved(player)) player.getInventory().setArmorContents(handler.loadArmor(player));
        handler.removeInventoryAndArmor(player);
    }

    private ItemStack findFeather(Player player) {
        return Arrays.stream(player.getInventory().getContents()).filter(Objects::nonNull)
                .filter(feathers::isFeather).findFirst().orElse(null);
    }

    private boolean consumeFeather(Player player, ItemStack feather) {
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        Economy economy = FF.econ;
        boolean vaultEnabled = config.getBoolean("Vault.enabled");
        double cost = config.getDouble("Vault.use-cost", 0);

        if (!playerData.hasUses(player)) {
            messages.send(player, "no_more_uses", java.util.Map.of("%ff_name%", feathers.getConfiguredName()));
            return false;
        }
        if (vaultEnabled && cost > 0) {
            if (economy == null) {
                messages.send(player, "economy-unavailable");
                return false;
            }
            if (!economy.has(player, cost)) {
                messages.send(player, "no_money", java.util.Map.of("%ff_name%", feathers.getConfiguredName()));
                return false;
            }
            EconomyResponse response = economy.withdrawPlayer(player, cost);
            if (!response.transactionSuccess()) {
                messages.send(player, "no_money", java.util.Map.of("%ff_name%", feathers.getConfiguredName()));
                return false;
            }
        }

        feather.setAmount(feather.getAmount() - 1);
        playerData.consume(player);
        messages.send(player, "use", java.util.Map.of("%ff_name%", feathers.getConfiguredName()));
        return true;
    }
}
