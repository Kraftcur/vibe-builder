package com.crimsonwarpedcraft.vibebuilder.listener;

import com.crimsonwarpedcraft.vibebuilder.VibeBuilderPlugin;
import com.crimsonwarpedcraft.vibebuilder.service.ConversationService;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Optional;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Routes chat messages into an active build conversation instead of public chat, and kicks off
 * generation once the conversation completes.
 */
public class ChatListener implements Listener {
  private final VibeBuilderPlugin plugin;
  private final ConversationService conversationService;

  /**
   * Creates the listener.
   *
   * @param plugin the plugin, used to start generation
   * @param conversationService tracks each player's build conversation
   */
  public ChatListener(VibeBuilderPlugin plugin, ConversationService conversationService) {
    this.plugin = plugin;
    this.conversationService = conversationService;
  }

  /** Feeds a chat message into the player's conversation, cancelling it from public chat. */
  @EventHandler
  public void onChat(AsyncChatEvent event) {
    if (!conversationService.hasActiveConversation(event.getPlayer())) {
      return;
    }

    event.setCancelled(true);
    String message = PlainTextComponentSerializer.plainText().serialize(event.message());

    Optional<ConversationService.BuildRequest> request =
        conversationService.handleChat(event.getPlayer(), message);

    request.ifPresent(r -> plugin.startGeneration(event.getPlayer(), r));
  }
}
