package com.crimsonwarpedcraft.exampleplugin;

import io.papermc.lib.PaperLib;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;


/**
 * Created by Levi Muniz on 7/29/20.
 *
 * @author Copyright (c) Levi Muniz. All Rights Reserved.
 */
public class ExamplePlugin extends JavaPlugin {

  @Override
  public void onEnable() {
    PaperLib.suggestPaper(this);

    saveDefaultConfig();

    // Register command
    PluginCommand exCommand = getCommand("ex");
    if (exCommand != null) {
      exCommand.setExecutor(new ExampleCommand());
      getLogger().info("Registered /ex command");
    } else {
      getLogger().warning("Failed to register /ex command - command not found in plugin.yml");
    }

    // Register event listener
    getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
    getLogger().info("Registered PlayerJoinListener");

    getLogger().info("ExamplePlugin has been enabled!");
  }

  @Override
  public void onDisable() {
    getLogger().info("ExamplePlugin has been disabled!");
  }
}
