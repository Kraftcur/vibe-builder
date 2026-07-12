package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.style.StyleLibrary;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

/**
 * Two-question chat flow after {@code /vibe build <prompt>}: scale, then
 * style. Produces a structured {@link BuildRequest} for the prompt builder.
 * Accessed from the async chat thread, so state is concurrent.
 */
public class ConversationService {
    private final Map<UUID, ConversationContext> contexts = new ConcurrentHashMap<>();

    /** The player's answers, ready to be turned into an AI prompt. */
    public record BuildRequest(String description, String scale, String style) {
    }

    private enum State {
        WAITING_FOR_SCALE,
        WAITING_FOR_STYLE
    }

    private static final class ConversationContext {
        private final String prompt;
        private String scale;
        private State state = State.WAITING_FOR_SCALE;

        private ConversationContext(String prompt) {
            this.prompt = prompt;
        }
    }

    public void startConversation(Player player, String initialPrompt) {
        contexts.put(player.getUniqueId(), new ConversationContext(initialPrompt));
        player.sendMessage(Component.text("Got it: \"" + initialPrompt + "\"",
                NamedTextColor.GREEN));
        player.sendMessage(Component.text(
                "How big should it be? (small, medium, large, or describe it — "
                        + "type 'cancel' to stop)",
                NamedTextColor.AQUA));
    }

    public boolean hasActiveConversation(Player player) {
        return contexts.containsKey(player.getUniqueId());
    }

    /** Ends the player's conversation. Returns false if there wasn't one. */
    public boolean cancel(Player player) {
        return contexts.remove(player.getUniqueId()) != null;
    }

    /**
     * Feeds a chat message into the conversation. Returns the finished
     * request once both questions are answered.
     */
    public Optional<BuildRequest> handleChat(Player player, String message) {
        ConversationContext ctx = contexts.get(player.getUniqueId());
        if (ctx == null) {
            return Optional.empty();
        }

        String trimmed = message.trim();
        if (trimmed.equalsIgnoreCase("cancel")) {
            contexts.remove(player.getUniqueId());
            player.sendMessage(Component.text("Build cancelled.", NamedTextColor.YELLOW));
            return Optional.empty();
        }

        if (ctx.state == State.WAITING_FOR_SCALE) {
            ctx.scale = trimmed;
            ctx.state = State.WAITING_FOR_STYLE;
            player.sendMessage(Component.text("Okay, size: " + trimmed + ".",
                    NamedTextColor.GREEN));
            player.sendMessage(Component.text(
                    "Pick a style: " + StyleLibrary.names()
                            + " — or describe your own, or type 'any'.",
                    NamedTextColor.AQUA));
            return Optional.empty();
        }

        // WAITING_FOR_STYLE
        contexts.remove(player.getUniqueId());
        String style = trimmed.equalsIgnoreCase("any") || trimmed.equalsIgnoreCase("skip")
                ? "" : trimmed;
        return Optional.of(new BuildRequest(ctx.prompt, ctx.scale, style));
    }
}
