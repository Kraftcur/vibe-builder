package com.crimsonwarpedcraft.vibebuilder;

import com.crimsonwarpedcraft.vibebuilder.ai.PromptBuilder;
import com.crimsonwarpedcraft.vibebuilder.command.VibeCommand;
import com.crimsonwarpedcraft.vibebuilder.config.ConfigManager;
import com.crimsonwarpedcraft.vibebuilder.listener.ChatListener;
import com.crimsonwarpedcraft.vibebuilder.listener.WandListener;
import com.crimsonwarpedcraft.vibebuilder.service.BuildService;
import com.crimsonwarpedcraft.vibebuilder.service.ConversationService;
import com.crimsonwarpedcraft.vibebuilder.service.GeminiService;
import com.crimsonwarpedcraft.vibebuilder.service.UndoService;
import com.crimsonwarpedcraft.vibebuilder.service.WandService;
import com.crimsonwarpedcraft.vibebuilder.style.BuildStyle;
import com.crimsonwarpedcraft.vibebuilder.style.StyleLibrary;
import io.papermc.lib.PaperLib;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * VibeBuilder: describe a structure in chat, and an AI architect designs it with curated style
 * palettes and real building technique, then it's placed lag-free over multiple ticks.
 */
public class VibeBuilderPlugin extends JavaPlugin {

  private ConfigManager configManager;
  private WandService wandService;
  private GeminiService geminiService;
  private BuildService buildService;
  private UndoService undoService;
  private ConversationService conversationService;

  @Override
  public void onEnable() {
    PaperLib.suggestPaper(this);
    saveDefaultConfig();

    this.configManager = new ConfigManager(this);
    this.wandService = new WandService(this);
    this.geminiService = new GeminiService(configManager);
    this.undoService = new UndoService(configManager.getUndoHistory());
    this.buildService = new BuildService(this, configManager, undoService);
    this.conversationService = new ConversationService();

    PluginCommand vibeCommand = getCommand("vibe");
    if (vibeCommand != null) {
      VibeCommand executor =
          new VibeCommand(this, wandService, conversationService, buildService, undoService);
      vibeCommand.setExecutor(executor);
      vibeCommand.setTabCompleter(executor);
    }

    getServer().getPluginManager().registerEvents(new WandListener(wandService), this);
    getServer()
        .getPluginManager()
        .registerEvents(new ChatListener(this, conversationService), this);

    getLogger().info("VibeBuilder enabled with " + StyleLibrary.all().size() + " build styles.");
  }

  @Override
  public void onDisable() {
    if (buildService != null) {
      buildService.cancelAll();
    }
    getLogger().info("VibeBuilder has been disabled!");
  }

  /** Reloads config.yml into the config manager. */
  public void reloadPluginConfig() {
    configManager.loadConfig();
  }

  /**
   * Turns a finished conversation into an AI request and, on success, starts the build at the
   * player's wand origin. Safe to call from the async chat thread.
   */
  public void startGeneration(Player player, ConversationService.BuildRequest request) {
    Location origin = wandService.getOrigin(player);
    if (origin == null) {
      player.sendMessage(
          Component.text(
              "Error: build origin lost. Set it again with " + "the wand.", NamedTextColor.RED));
      return;
    }

    BuildStyle style = StyleLibrary.find(request.style()).orElse(null);
    String userPrompt =
        PromptBuilder.userPrompt(
            request.description(),
            request.scale(),
            style,
            request.style(),
            wandService.getEntranceDirection(player));

    player.sendMessage(
        Component.text(
            "Designing your "
                + (style != null ? style.name() + "-style " : "")
                + "structure... this can take a minute for large builds.",
            NamedTextColor.YELLOW));

    geminiService
        .generateStructure(userPrompt)
        .thenAccept(
            result ->
                getServer()
                    .getScheduler()
                    .runTask(
                        this,
                        () -> {
                          if (result.blocks().isEmpty()) {
                            player.sendMessage(
                                Component.text(
                                    "The AI returned no blocks. Try rephrasing the prompt.",
                                    NamedTextColor.RED));
                            return;
                          }
                          if (result.invalidActions() > 0) {
                            player.sendMessage(
                                Component.text(
                                    result.invalidActions() + " malformed actions were skipped.",
                                    NamedTextColor.YELLOW));
                          }
                          if (result.truncated()) {
                            player.sendMessage(
                                Component.text(
                                    "Design hit the block cap and was truncated (see "
                                        + "build.max_total_blocks in config).",
                                    NamedTextColor.YELLOW));
                          }
                          buildService.build(player, origin, result.blocks());
                        }))
        .exceptionally(
            e -> {
              Throwable cause = e.getCause() != null ? e.getCause() : e;
              getServer()
                  .getScheduler()
                  .runTask(
                      this,
                      () ->
                          player.sendMessage(
                              Component.text(
                                  "Generation failed: " + cause.getMessage(), NamedTextColor.RED)));
              getLogger().warning("Generation failed: " + cause);
              return null;
            });
  }
}
