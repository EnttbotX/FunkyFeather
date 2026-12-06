package x.Entt.FunkyFeather.Utils;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class InvHandler {
    private static final InvHandler INSTANCE = new InvHandler();
    private final Map<UUID, ItemStack[]> inventories = new HashMap<>();
    private final Map<UUID, ItemStack[]> armors = new HashMap<>();

    private InvHandler() {}
    public static InvHandler getInstance() { return INSTANCE; }

    public void saveInventoryAndArmor(Player player) {
        inventories.put(player.getUniqueId(), cloneItems(player.getInventory().getContents()));
        armors.put(player.getUniqueId(), cloneItems(player.getInventory().getArmorContents()));
    }

    public ItemStack[] loadInventory(Player player) { return cloneItems(inventories.get(player.getUniqueId())); }
    public ItemStack[] loadArmor(Player player) { return cloneItems(armors.get(player.getUniqueId())); }
    public void removeInventoryAndArmor(Player player) {
        inventories.remove(player.getUniqueId());
        armors.remove(player.getUniqueId());
    }
    public boolean hasInventorySaved(Player player) { return inventories.containsKey(player.getUniqueId()); }
    public boolean hasArmorSaved(Player player) { return armors.containsKey(player.getUniqueId()); }

    private ItemStack[] cloneItems(ItemStack[] items) {
        if (items == null) return null;
        ItemStack[] copy = new ItemStack[items.length];
        for (int i = 0; i < items.length; i++) copy[i] = items[i] == null ? null : items[i].clone();
        return copy;
    }
}
