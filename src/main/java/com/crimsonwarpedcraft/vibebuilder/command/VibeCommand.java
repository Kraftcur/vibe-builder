package com.crimsonwarpedcraft.vibebuilder.command;

import com.crimsonwarpedcraft.vibebuilder.VibeBuilderPlugin;
import com.crimsonwarpedcraft.vibebuilder.service.BuildService;
import com.crimsonwarpedcraft.vibebuilder.service.ConversationService;
import com.crimsonwarpedcraft.vibebuilder.service.UndoService;
import com.crimsonwarpedcraft.vibebuilder.service.WandService;
import com.crimsonwarpedcraft.vibebuilder.style.BuildStyle;
import com.crimsonwarpedcraft.vibebuilder.style.StyleLibrary;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * The /vibe command: wand, build, styles, undo, cancel, reload, help.
 */
public class VibeCommand implements CommandExecutor, TabCompleter {
    private static final List<String> SUBCOMMANDS = List.of(
            "wand", "build", "styles", "undo", "cancel", "reload", "help");

    private final VibeBuilderPlugin plugin;
    private final WandService wandService;
    private final ConversationService conversationService;
    private final BuildService buildService;
    private final UndoService undoService;

    public VibeCommand(
            VibeBuilderPlugin plugin,
            WandService wandService,
            ConversationService conversationService,
            BuildService buildService,
            UndoService undoService) {
        this.plugin = plugin;
        this.wandService = wandService;
        this.conversationService = conversationService;
        this.buildService = buildService;
        this.undoService = undoService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
            @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.",
                    NamedTextColor.RED));
            return true;
        }

        String sub = args.length == 0 ? "help" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "wand" -> {
                player.getInventory().addItem(wandService.getWandItem());
                player.sendMessage(Component.text(
                        "You have received the Vibe Builder Wand. Right-click a block to set "
                                + "the build origin.", NamedTextColor.GREEN));
            }
            case "build" -> handleBuild(player, args);
            case "styles" -> handleStyles(player);
            case "undo" -> handleUndo(player);
            case "cancel" -> handleCancel(player);
            case "reload" -> {
                if (!player.hasPermission("vibebuilder.reload")) {
                    player.sendMessage(Component.text("You don't have permission to do that.",
                            NamedTextColor.RED));
                    return true;
                }
                plugin.reloadPluginConfig();
                player.sendMessage(Component.text("VibeBuilder config reloaded.",
                        NamedTextColor.GREEN));
            }
            default -> sendHelp(player);
        }
        return true;
    }

    private void handleBuild(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(Component.text("Usage: /vibe build <what to build>",
                    NamedTextColor.RED));
            return;
        }
        if (wandService.getOrigin(player) == null) {
            player.sendMessage(Component.text(
                    "Set a build origin first: /vibe wand, then right-click a block.",
                    NamedTextColor.RED));
            return;
        }
        if (buildService.isBusy(player)) {
            player.sendMessage(Component.text(
                    "You already have a build in progress. /vibe cancel to stop it.",
                    NamedTextColor.RED));
            return;
        }
        String prompt = Arrays.stream(args).skip(1).collect(Collectors.joining(" "));
        conversationService.startConversation(player, prompt);
    }

    private void handleStyles(Player player) {
        player.sendMessage(Component.text("Available build styles:", NamedTextColor.GOLD));
        for (BuildStyle style : StyleLibrary.all()) {
            player.sendMessage(Component.text("  " + style.name(), NamedTextColor.YELLOW)
                    .append(Component.text(" — " + style.description(),
                            NamedTextColor.GRAY)));
        }
        player.sendMessage(Component.text(
                "Answer the style question during /vibe build with any of these (or your "
                        + "own words).", NamedTextColor.DARK_GRAY));
    }

    private void handleUndo(Player player) {
        if (buildService.isBusy(player)) {
            player.sendMessage(Component.text(
                    "Wait for the current build to finish (or /vibe cancel it) first.",
                    NamedTextColor.RED));
            return;
        }
        Optional<UndoService.Snapshot> snapshot = undoService.pop(player);
        if (snapshot.isEmpty()) {
            player.sendMessage(Component.text("Nothing to undo.", NamedTextColor.YELLOW));
            return;
        }
        buildService.restore(player, snapshot.get());
    }

    private void handleCancel(Player player) {
        boolean cancelledBuild = buildService.cancel(player);
        boolean cancelledConversation = conversationService.cancel(player);
        if (cancelledBuild) {
            player.sendMessage(Component.text(
                    "Build cancelled. Blocks already placed remain (undo history is only "
                            + "saved for completed builds).", NamedTextColor.YELLOW));
        } else if (cancelledConversation) {
            player.sendMessage(Component.text("Conversation cancelled.",
                    NamedTextColor.YELLOW));
        } else {
            player.sendMessage(Component.text("Nothing to cancel.", NamedTextColor.YELLOW));
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage(Component.text("VibeBuilder — AI structure generator",
                NamedTextColor.GOLD));
        player.sendMessage(help("/vibe wand", "get the origin-selection wand"));
        player.sendMessage(help("/vibe build <prompt>", "generate and build a structure"));
        player.sendMessage(help("/vibe styles", "list curated build styles"));
        player.sendMessage(help("/vibe undo", "revert your last build"));
        player.sendMessage(help("/vibe cancel", "stop the current build or conversation"));
        if (player.hasPermission("vibebuilder.reload")) {
            player.sendMessage(help("/vibe reload", "reload config.yml"));
        }
    }

    private Component help(String cmd, String description) {
        return Component.text("  " + cmd, NamedTextColor.YELLOW)
                .append(Component.text(" — " + description, NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
            @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return SUBCOMMANDS.stream()
                    .filter(s -> s.startsWith(prefix))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
