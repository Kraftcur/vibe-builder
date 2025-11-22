package com.crimsonwarpedcraft.vibebuilder.service;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WandService {
    private final NamespacedKey wandKey;
    private final Map<UUID, Location> selections = new HashMap<>();

    public WandService(JavaPlugin plugin) {
        this.wandKey = new NamespacedKey(plugin, "vibe_wand");
    }

    public ItemStack getWandItem() {
        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        ItemMeta meta = wand.getItemMeta();
        meta.displayName(Component.text("Vibe Builder Wand", NamedTextColor.GOLD));
        meta.lore(List.of(
            Component.text("Right-click block to set build origin", NamedTextColor.GRAY)
        ));
        meta.getPersistentDataContainer().set(wandKey, PersistentDataType.BYTE, (byte) 1);
        wand.setItemMeta(meta);
        return wand;
    }

    public boolean isWand(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(wandKey, PersistentDataType.BYTE);
    }

    public void setOrigin(Player player, Location location) {
        selections.put(player.getUniqueId(), location);
        player.sendMessage(Component.text("Build origin set to " + 
            location.getBlockX() + ", " + 
            location.getBlockY() + ", " + 
            location.getBlockZ(), NamedTextColor.GREEN));
    }

    public Location getOrigin(Player player) {
        return selections.get(player.getUniqueId());
    }
}

