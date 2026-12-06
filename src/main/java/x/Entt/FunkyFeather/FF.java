package x.Entt.FunkyFeather;

import net.milkbowl.vault.economy.Economy;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import x.Entt.FunkyFeather.CMDs.mCMD;
import x.Entt.FunkyFeather.Events.Events;
import x.Entt.FunkyFeather.Utils.FileHandler;
import x.Entt.FunkyFeather.Utils.FileType;
import x.Entt.FunkyFeather.Utils.Text;
import x.Entt.FunkyFeather.Utils.Updater;

import java.util.Objects;

public class FF extends JavaPlugin {
    public static String prefix = "";
    public static Economy econ;

    private Metrics metrics;
    private Updater updater;
    private FileHandler fh;

    @Override
    public void onEnable() {
        fh = new FileHandler(this);
        fh.saveDefaults();
        prefix = fh.get(FileType.MESSAGES).getString("prefix", "&8[&aFunkyFeather&8] &r");
        setupEconomy();
        updater = new Updater(this, 115289);
        metrics = new Metrics(this, 21442);
        registerCommands();
        registerEvents();
        if (fh.get(FileType.CONFIG).getBoolean("updater.enabled")) {
            updater.checkAsync();
        }
        Text.log(prefix + "&av" + getDescription().getVersion() + " &2Enabled!");
    }

    @Override
    public void onDisable() {
        if (metrics != null) metrics.shutdown();
        if (fh != null) fh.save(FileType.DATA);
        Text.log(prefix + "&av" + getDescription().getVersion() + " &cDisabled");
    }

    private void registerCommands() {
        mCMD command = new mCMD(this);
        Objects.requireNonNull(getCommand("funkyfeather")).setExecutor(command);
        getCommand("funkyfeather").setTabCompleter(command);
    }

    private void registerEvents() {
        getServer().getPluginManager().registerEvents(new Events(this), this);
    }

    private void setupEconomy() {
        econ = null;
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) return;
        RegisteredServiceProvider<Economy> provider = getServer().getServicesManager().getRegistration(Economy.class);
        if (provider != null) econ = provider.getProvider();
        if (fh.get(FileType.CONFIG).getBoolean("Vault.enabled") && econ == null) {
            getLogger().warning("Vault is enabled in config, but no economy provider is available.");
        }
    }

    public void reloadPlugin() {
        fh.load(FileType.CONFIG);
        fh.load(FileType.MESSAGES);
        fh.load(FileType.DATA);
        prefix = fh.get(FileType.MESSAGES).getString("prefix", "&8[&aFunkyFeather&8] &r");
        setupEconomy();
        if (fh.get(FileType.CONFIG).getBoolean("updater.enabled")) updater.checkAsync();
    }

    public FileHandler getFH() { return fh; }
    public Updater getUpdater() { return updater; }
}
