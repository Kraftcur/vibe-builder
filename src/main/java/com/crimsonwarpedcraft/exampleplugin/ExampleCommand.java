package com.crimsonwarpedcraft.exampleplugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Command handler for the /ex command.
 *
 * @author Copyright (c) Levi Muniz. All Rights Reserved.
 */
public class ExampleCommand implements CommandExecutor {

  @Override
  public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                          @NotNull String label, @NotNull String[] args) {
    if (args.length == 0) {
      // Show help message
      sender.sendMessage(Component.text("ExamplePlugin Commands:", NamedTextColor.GOLD));
      sender.sendMessage(Component.text("/ex hello - Say hello!", NamedTextColor.YELLOW));
      sender.sendMessage(Component.text("/ex info - Show plugin info", NamedTextColor.YELLOW));
      return true;
    }

    switch (args[0].toLowerCase()) {
      case "hello":
        handleHello(sender);
        return true;
      case "info":
        handleInfo(sender);
        return true;
      default:
        sender.sendMessage(Component.text("Unknown command. Type /ex for help.",
            NamedTextColor.RED));
        return true;
    }
  }

  private void handleHello(@NotNull CommandSender sender) {
    if (sender instanceof Player) {
      Player player = (Player) sender;
      sender.sendMessage(Component.text("Hello, " + player.getName() + "! ", NamedTextColor.GREEN)
          .append(Component.text("The plugin is working! ", NamedTextColor.AQUA))
          .append(Component.text("✓", NamedTextColor.GREEN)));
    } else {
      sender.sendMessage(Component.text("Hello from ExamplePlugin!", NamedTextColor.GREEN));
    }
  }

  private void handleInfo(@NotNull CommandSender sender) {
    sender.sendMessage(Component.text("═══ ExamplePlugin Info ═══", NamedTextColor.GOLD));
    sender.sendMessage(Component.text("This is a template plugin for PaperMC!",
        NamedTextColor.YELLOW));
    sender.sendMessage(Component.text("Created using the CrimsonWarpedCraft template",
        NamedTextColor.GRAY));
    sender.sendMessage(Component.text("Status: ", NamedTextColor.AQUA)
        .append(Component.text("Running ✓", NamedTextColor.GREEN)));
  }
}
