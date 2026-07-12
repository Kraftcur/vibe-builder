package com.crimsonwarpedcraft.vibebuilder.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * The build-origin wand. Besides the origin location, it records which side
 * the player was standing on, so the AI can be told where to put the
 * entrance.
 */
public class WandService {
    private final NamespacedKey wandKey;
    private final Map<UUID, Location> selections = new ConcurrentHashMap<>();
    private final Map<UUID, BlockFace> entranceFacings = new ConcurrentHashMap<>();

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
        if (item == null || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta().getPersistentDataContainer()
                .has(wandKey, PersistentDataType.BYTE);
    }

    public void setOrigin(Player player, Location location) {
        selections.put(player.getUniqueId(), location);
        // The player is looking AT the site, so they stand on the opposite
        // side of where they face — that's where the entrance should go.
        entranceFacings.put(player.getUniqueId(), player.getFacing().getOppositeFace());
        player.sendMessage(Component.text("Build origin set to "
                + location.getBlockX() + ", "
                + location.getBlockY() + ", "
                + location.getBlockZ(), NamedTextColor.GREEN));
    }

    public Location getOrigin(Player player) {
        return selections.get(player.getUniqueId());
    }

    /** Cardinal name of the side the entrance should face, or null. */
    public String getEntranceDirection(Player player) {
        BlockFace face = entranceFacings.get(player.getUniqueId());
        return face == null ? null : face.name().toLowerCase(java.util.Locale.ROOT);
    }
}
