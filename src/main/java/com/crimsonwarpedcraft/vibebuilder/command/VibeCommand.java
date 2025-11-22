package com.crimsonwarpedcraft.vibebuilder.command;

import com.crimsonwarpedcraft.vibebuilder.service.ConversationService;
import com.crimsonwarpedcraft.vibebuilder.service.WandService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.stream.Collectors;

public class VibeCommand implements CommandExecutor {
    private final WandService wandService;
    private final ConversationService conversationService;

    public VibeCommand(WandService wandService, ConversationService conversationService) {
        this.wandService = wandService;
        this.conversationService = conversationService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            return false;
        }

        String subCommand = args[0].toLowerCase();

        if (subCommand.equals("wand")) {
            player.getInventory().addItem(wandService.getWandItem());
            player.sendMessage(Component.text("You have received the Vibe Builder Wand.", NamedTextColor.GREEN));
            return true;
        }

        if (subCommand.equals("build")) {
            if (args.length < 2) {
                player.sendMessage(Component.text("Usage: /vibe build <prompt>", NamedTextColor.RED));
                return true;
            }
            
            if (wandService.getOrigin(player) == null) {
                player.sendMessage(Component.text("You must set a build origin first! Use /vibe wand.", NamedTextColor.RED));
                return true;
            }

            String prompt = Arrays.stream(args).skip(1).collect(Collectors.joining(" "));
            conversationService.startConversation(player, prompt);
            return true;
        }

        return false;
    }
}

