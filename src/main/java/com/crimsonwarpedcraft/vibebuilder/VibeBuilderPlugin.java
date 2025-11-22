package com.crimsonwarpedcraft.vibebuilder;

import com.crimsonwarpedcraft.vibebuilder.command.VibeCommand;
import com.crimsonwarpedcraft.vibebuilder.config.ConfigManager;
import com.crimsonwarpedcraft.vibebuilder.listener.ChatListener;
import com.crimsonwarpedcraft.vibebuilder.listener.WandListener;
import com.crimsonwarpedcraft.vibebuilder.service.BuildService;
import com.crimsonwarpedcraft.vibebuilder.service.ConversationService;
import com.crimsonwarpedcraft.vibebuilder.service.GeminiService;
import com.crimsonwarpedcraft.vibebuilder.service.WandService;
import io.papermc.lib.PaperLib;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class VibeBuilderPlugin extends JavaPlugin {

    private ConfigManager configManager;
    private WandService wandService;
    private GeminiService geminiService;
    private BuildService buildService;
    private ConversationService conversationService;

    @Override
    public void onEnable() {
        PaperLib.suggestPaper(this);
        saveDefaultConfig();

        // Initialize Services
        this.configManager = new ConfigManager(this);
        this.wandService = new WandService(this);
        this.geminiService = new GeminiService(configManager);
        this.buildService = new BuildService(this);
        this.conversationService = new ConversationService();

        // Register Commands
        if (getCommand("vibe") != null) {
            getCommand("vibe").setExecutor(new VibeCommand(wandService, conversationService));
        }

        // Register Listeners
        getServer().getPluginManager().registerEvents(new WandListener(wandService), this);
        getServer().getPluginManager().registerEvents(new ChatListener(this, conversationService), this);

        getLogger().info("VibeBuilder has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("VibeBuilder has been disabled!");
    }

    public void startGeneration(Player player, String finalPrompt) {
        Location origin = wandService.getOrigin(player);
        if (origin == null) {
            player.sendMessage(Component.text("Error: Origin lost.", NamedTextColor.RED));
            return;
        }

        player.sendMessage(Component.text("Generating structure... This may take a moment.", NamedTextColor.YELLOW));

        geminiService.generateStructure(finalPrompt)
            .thenAccept(blocks -> {
                // Switch to main thread for building
                getServer().getScheduler().runTask(this, () -> {
                    if (blocks.isEmpty()) {
                        player.sendMessage(Component.text("AI returned no blocks or failed to parse.", NamedTextColor.RED));
                    } else {
                        buildService.build(player, origin, blocks);
                    }
                });
            })
            .exceptionally(e -> {
                getServer().getScheduler().runTask(this, () -> {
                    player.sendMessage(Component.text("Generation failed: " + e.getMessage(), NamedTextColor.RED));
                    e.printStackTrace();
                });
                return null;
            });
    }
}
