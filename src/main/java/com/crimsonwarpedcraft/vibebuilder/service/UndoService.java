package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.model.BlockChange;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;

/**
 * Per-player undo history. Each build pushes a snapshot of the blocks it overwrote; {@code /vibe
 * undo} pops the most recent snapshot and restores it.
 */
public class UndoService {

  /** A build's worth of overwritten blocks in one world. */
  public record Snapshot(UUID worldId, List<BlockChange> changes) {
    /** Stores an immutable copy of the change list. */
    public Snapshot {
      changes = List.copyOf(changes);
    }
  }

  private final Map<UUID, Deque<Snapshot>> history = new ConcurrentHashMap<>();
  private final int maxDepth;

  /**
   * Creates the history store.
   *
   * @param maxDepth how many builds each player can undo (at least 1)
   */
  public UndoService(int maxDepth) {
    this.maxDepth = Math.max(1, maxDepth);
  }

  /** Records a snapshot for the player, evicting the oldest past maxDepth. */
  public void push(Player player, Snapshot snapshot) {
    if (snapshot.changes().isEmpty()) {
      return;
    }
    Deque<Snapshot> deque = history.computeIfAbsent(player.getUniqueId(), id -> new ArrayDeque<>());
    synchronized (deque) {
      deque.push(snapshot);
      while (deque.size() > maxDepth) {
        deque.removeLast();
      }
    }
  }

  /** Removes and returns the player's most recent snapshot, if any. */
  public Optional<Snapshot> pop(Player player) {
    Deque<Snapshot> deque = history.get(player.getUniqueId());
    if (deque == null) {
      return Optional.empty();
    }
    synchronized (deque) {
      return Optional.ofNullable(deque.poll());
    }
  }
}
