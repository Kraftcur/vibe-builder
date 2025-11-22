package com.crimsonwarpedcraft.vibebuilder.listener;

import com.crimsonwarpedcraft.vibebuilder.service.WandService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public class WandListener implements Listener {
    private final WandService wandService;

    public WandListener(WandService wandService) {
        this.wandService = wandService;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.hasItem()) return;
        
        if (wandService.isWand(event.getItem())) {
            event.setCancelled(true);
            if (event.getClickedBlock() != null) {
                wandService.setOrigin(event.getPlayer(), event.getClickedBlock().getLocation().add(0, 1, 0));
            }
        }
    }
}

