package com.crimsonwarpedcraft.vibebuilder.service;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class ConversationService {
    private final Map<UUID, ConversationContext> contexts = new HashMap<>();

    public enum State {
        WAITING_FOR_SCALE,
        WAITING_FOR_STYLE
    }

    public static class ConversationContext {
        public String prompt;
        public String scale;
        public State state;

        public ConversationContext(String prompt) {
            this.prompt = prompt;
            this.state = State.WAITING_FOR_SCALE;
        }
    }

    public void startConversation(Player player, String initialPrompt) {
        contexts.put(player.getUniqueId(), new ConversationContext(initialPrompt));
        player.sendMessage(Component.text("Got it: \"" + initialPrompt + "\"", NamedTextColor.GREEN));
        player.sendMessage(Component.text("How big should it be? (Small, Medium, Large, or Custom)", NamedTextColor.AQUA));
    }

    public boolean hasActiveConversation(Player player) {
        return contexts.containsKey(player.getUniqueId());
    }

    public Optional<String> handleChat(Player player, String message) {
        ConversationContext ctx = contexts.get(player.getUniqueId());
        if (ctx == null) return Optional.empty();

        if (ctx.state == State.WAITING_FOR_SCALE) {
            ctx.scale = message;
            ctx.state = State.WAITING_FOR_STYLE;
            player.sendMessage(Component.text("Okay, size: " + message + ".", NamedTextColor.GREEN));
            player.sendMessage(Component.text("Any specific style or material preference? (e.g. Medieval, Modern, Stone, Wood)", NamedTextColor.AQUA));
            return Optional.empty();
        } else if (ctx.state == State.WAITING_FOR_STYLE) {
            String finalPrompt = "Build a " + ctx.prompt + ". Scale: " + ctx.scale + ". Style: " + message + ".";
            contexts.remove(player.getUniqueId());
            return Optional.of(finalPrompt);
        }
        
        return Optional.empty();
    }
}

