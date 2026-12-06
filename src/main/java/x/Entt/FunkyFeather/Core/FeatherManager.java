package x.Entt.FunkyFeather.Core;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import x.Entt.FunkyFeather.FF;
import x.Entt.FunkyFeather.Utils.FileType;
import x.Entt.FunkyFeather.Utils.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class FeatherManager {
    private static final List<String> USELESS_ENCHANTMENTS = List.of(
            "unbreaking"
    );

    private final FF plugin;
    private final NamespacedKey key;

    public FeatherManager(FF plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "funky_feather");
    }

    public ItemStack create() {
        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        Material material = Material.matchMaterial(config.getString("Feather.Material", "FEATHER"));
        if (material == null) material = Material.FEATHER;

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName(Text.color(config.getString("Feather.Name", "&2Funky Feather")));
        meta.setLore(Text.colorList(config.getStringList("Feather.Lore")));
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        Enchantment enchantment = getRandomUselessEnchantment();
        if (enchantment != null) meta.addEnchant(enchantment, 1, true);

        item.setItemMeta(meta);
        return item;
    }

    private Enchantment getRandomUselessEnchantment() {
        List<Enchantment> available = new ArrayList<>();
        for (String name : USELESS_ENCHANTMENTS) {
            Enchantment enchantment = Enchantment.getByKey(NamespacedKey.minecraft(name));
            if (enchantment != null) available.add(enchantment);
        }
        if (available.isEmpty()) return Enchantment.getByKey(NamespacedKey.minecraft("unbreaking"));
        return available.get(ThreadLocalRandom.current().nextInt(available.size()));
    }

    public boolean isFeather(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) return true;

        FileConfiguration config = plugin.getFH().get(FileType.CONFIG);
        Material material = Material.matchMaterial(config.getString("Feather.Material", "FEATHER"));
        if (material == null || item.getType() != material) return false;
        if (!Text.color(config.getString("Feather.Name", "&2Funky Feather")).equals(meta.getDisplayName())) return false;
        if (!Text.colorList(config.getStringList("Feather.Lore")).equals(meta.getLore())) return false;

        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return true;
    }

    public String getConfiguredName() {
        return Text.color(plugin.getFH().get(FileType.CONFIG).getString("Feather.Name", "Funky Feather"));
    }
}
