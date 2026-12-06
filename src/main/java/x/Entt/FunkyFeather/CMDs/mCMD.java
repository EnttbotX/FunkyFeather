package x.Entt.FunkyFeather.CMDs;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import x.Entt.FunkyFeather.Core.FeatherManager;
import x.Entt.FunkyFeather.FF;
import x.Entt.FunkyFeather.Utils.FileType;
import x.Entt.FunkyFeather.Utils.Text;
import x.Entt.FunkyFeather.Utils.MessageManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class mCMD implements CommandExecutor, TabCompleter {
    private final FF plugin;
    private final FeatherManager feathers;
    private final MessageManager messages;

    public mCMD(FF plugin) {
        this.plugin = plugin;
        this.feathers = new FeatherManager(plugin);
        this.messages = new MessageManager(plugin);
    }

    @Override
    public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            help(sender);
            return true;
        }
        return switch (args[0].toLowerCase(Locale.ROOT)) {
            case "setrespawn" -> setRespawn(sender);
            case "reload" -> reload(sender);
            case "give" -> give(sender, args);
            default -> { help(sender); yield true; }
        };
    }

    private void help(CommandSender sender) {
        sender.sendMessage(Text.color("&2========== " + FF.prefix + "&2&l=========="));
        sender.sendMessage(Text.color("&a/ff setrespawn &7- Sets the respawn point."));
        sender.sendMessage(Text.color("&a/ff reload &7- Reloads configuration and messages."));
        sender.sendMessage(Text.color("&a/ff give <player> [-w] &7- Gives a Funky Feather."));
        sender.sendMessage(Text.color("&2========== " + FF.prefix + "&2&l=========="));
    }

    private boolean setRespawn(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            send(sender, "for-players");
            return true;
        }
        if (!sender.hasPermission("ff.setrespawn")) {
            send(sender, "no_permission");
            return true;
        }
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        if (!config.getBoolean("respawn-zone.enabled")) {
            send(sender, "respawn-disabled");
            return true;
        }
        Location location = player.getLocation();
        config.set("respawn-zone.world", location.getWorld().getName());
        config.set("respawn-zone.x", location.getX());
        config.set("respawn-zone.y", location.getY());
        config.set("respawn-zone.z", location.getZ());
        config.set("respawn-zone.yaw", location.getYaw());
        config.set("respawn-zone.pitch", location.getPitch());
        plugin.getFH().save(FileType.CONFIG);
        send(sender, "set-respawn");
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("ff.admin")) {
            send(sender, "no_permission");
            return true;
        }
        plugin.reloadPlugin();
        send(sender, "reload");
        return true;
    }

    private boolean give(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ff.give")) {
            send(sender, "no_permission");
            return true;
        }
        if (args.length < 2) {
            send(sender, "usage-give");
            return true;
        }
        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            send(sender, "player-not-found");
            return true;
        }
        boolean free = args.length > 2 && args[2].equalsIgnoreCase("-w");
        if (args.length > 2 && !free) {
            send(sender, "usage-give");
            return true;
        }
        if (free && !sender.hasPermission("ff.withoutcost")) {
            send(sender, "no_permission");
            return true;
        }

        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        Economy economy = FF.econ;
        boolean vaultEnabled = config.getBoolean("Vault.enabled");
        double cost = config.getDouble("Vault.give-cost", 0);
        if (!free && vaultEnabled && cost > 0) {
            if (!(sender instanceof Player p)) {
                send(sender, "console-payment-unavailable");
                return true;
            }
            if (economy == null) {
                send(sender, "economy-unavailable");
                return true;
            }
            if (!economy.has(p, cost)) {
                send(sender, "no_money");
                return true;
            }
            economy.withdrawPlayer(p, cost);
        }

        ItemStack item = feathers.create();
        var leftovers = target.getInventory().addItem(item);
        leftovers.values().forEach(stack -> target.getWorld().dropItemNaturally(target.getLocation(), stack));
        if (free) send(sender, "give-no-cost", "%player%", target.getName());
        else send(sender, "give", "%player%", target.getName());
        if (sender != target) send(target, "feather-received");
        return true;
    }

    private void send(CommandSender sender, String path) { messages.send(sender, path); }

    private void send(CommandSender sender, String path, String placeholder, String value) {
        messages.send(sender, path, java.util.Map.of(placeholder, value));
    }

    @Override
    public List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String alias, String[] args) {
        if (args.length == 1) return List.of("give", "reload", "help", "setrespawn").stream().filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).collect(Collectors.toList());
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return plugin.getServer().getOnlinePlayers().stream().map(Player::getName).filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))).collect(Collectors.toList());
        if (args.length == 3 && args[0].equalsIgnoreCase("give") && sender.hasPermission("ff.withoutcost")) return List.of("-w");
        return new ArrayList<>();
    }
}
