package com.crimsonwarpedcraft.exampleplugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Listener for player join events.
 *
 * @author Copyright (c) Levi Muniz. All Rights Reserved.
 */
public class PlayerJoinListener implements Listener {

  @EventHandler
  public void onPlayerJoin(PlayerJoinEvent event) {
    // Send a welcome message to the player
    event.getPlayer().sendMessage(
        Component.text("Welcome to the server, " + event.getPlayer().getName() + "!",
            NamedTextColor.GOLD)
            .append(Component.newline())
            .append(Component.text("Type ", NamedTextColor.GRAY))
            .append(Component.text("/ex", NamedTextColor.YELLOW))
            .append(Component.text(" to see what this plugin can do!", NamedTextColor.GRAY))
    );

    // Customize the join message (optional)
    event.joinMessage(
        Component.text("→ ", NamedTextColor.GREEN)
            .append(Component.text(event.getPlayer().getName(), NamedTextColor.YELLOW))
            .append(Component.text(" joined the game", NamedTextColor.GRAY))
    );
  }
}
