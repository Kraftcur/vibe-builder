package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.config.ConfigManager;
import com.crimsonwarpedcraft.vibebuilder.model.BlockChange;
import com.crimsonwarpedcraft.vibebuilder.model.GeneratedBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Places blocks over multiple ticks without lagging the server.
 *
 * <p>Performance measures:
 * <ul>
 *   <li>Placement uses {@code setBlockData(data, false)} — no physics
 *       updates, no per-block neighbor recalculation cascade.</li>
 *   <li>Each tick is bounded by BOTH a block count and a wall-clock time
 *       budget, so one slow tick (light recalcs, chunk edges) can't stall
 *       the server.</li>
 *   <li>Block-state strings are parsed once and cached, not per placement.
 *       Fill regions arrive pre-expanded and deduplicated from the parser.</li>
 * </ul>
 *
 * <p>Every build captures the blocks it overwrites so it can be undone.
 */
public class BuildService {
    private final JavaPlugin plugin;
    private final ConfigManager config;
    private final UndoService undoService;

    /** Parsed block-state cache; main thread only. Empty = invalid id. */
    private final Map<String, Optional<BlockData>> blockDataCache = new HashMap<>();

    private final Map<UUID, BukkitRunnable> activeTasks = new ConcurrentHashMap<>();

    public BuildService(JavaPlugin plugin, ConfigManager config, UndoService undoService) {
        this.plugin = plugin;
        this.config = config;
        this.undoService = undoService;
    }

    /** True if the player already has a build (or undo) in progress. */
    public boolean isBusy(Player player) {
        return activeTasks.containsKey(player.getUniqueId());
    }

    /** Cancels the player's in-progress build. Returns false if none. */
    public boolean cancel(Player player) {
        BukkitRunnable task = activeTasks.remove(player.getUniqueId());
        if (task == null) {
            return false;
        }
        task.cancel();
        return true;
    }

    /** Cancels all running build tasks (plugin shutdown). */
    public void cancelAll() {
        activeTasks.values().forEach(BukkitRunnable::cancel);
        activeTasks.clear();
    }

    /** Starts a tick-batched build at the origin. Call from the main thread. */
    public void build(Player player, Location origin, List<GeneratedBlock> blocks) {
        World world = origin.getWorld();
        if (world == null) {
            player.sendMessage(Component.text("Build origin world is not loaded.",
                    NamedTextColor.RED));
            return;
        }
        player.sendMessage(Component.text("Building " + blocks.size() + " blocks...",
                NamedTextColor.GREEN));

        BuildTask task = new BuildTask(player, world,
                origin.getBlockX(), origin.getBlockY(), origin.getBlockZ(), blocks);
        activeTasks.put(player.getUniqueId(), task);
        task.runTaskTimer(plugin, 1L, 1L);
    }

    /** Restores an undo snapshot, batched the same way as builds. */
    public void restore(Player player, UndoService.Snapshot snapshot) {
        World world = Bukkit.getWorld(snapshot.worldId());
        if (world == null) {
            player.sendMessage(Component.text("Cannot undo: that world is not loaded.",
                    NamedTextColor.RED));
            return;
        }
        player.sendMessage(Component.text(
                "Undoing " + snapshot.changes().size() + " blocks...", NamedTextColor.YELLOW));

        RestoreTask task = new RestoreTask(player, world, snapshot.changes());
        activeTasks.put(player.getUniqueId(), task);
        task.runTaskTimer(plugin, 1L, 1L);
    }

    private Optional<BlockData> resolve(String rawBlock) {
        String key = rawBlock.toLowerCase(Locale.ROOT).trim();
        return blockDataCache.computeIfAbsent(key, k -> {
            try {
                return Optional.of(Bukkit.createBlockData(k));
            } catch (IllegalArgumentException e) {
                // Fall back to the bare material if only the states were bad.
                int bracket = k.indexOf('[');
                String base = bracket >= 0 ? k.substring(0, bracket) : k;
                Material material = Material.matchMaterial(base);
                if (material != null && material.isBlock()) {
                    return Optional.of(material.createBlockData());
                }
                return Optional.empty();
            }
        });
    }

    /** Places generated blocks under a per-tick block and time budget. */
    private final class BuildTask extends BukkitRunnable {
        private final Player player;
        private final World world;
        private final int originX;
        private final int originY;
        private final int originZ;
        private final List<GeneratedBlock> blocks;
        private final List<BlockChange> undo;
        private int cursor;
        private int skipped;
        private int ticks;

        BuildTask(Player player, World world, int originX, int originY, int originZ,
                List<GeneratedBlock> blocks) {
            this.player = player;
            this.world = world;
            this.originX = originX;
            this.originY = originY;
            this.originZ = originZ;
            this.blocks = blocks;
            this.undo = new ArrayList<>(blocks.size());
        }

        @Override
        public void run() {
            ticks++;
            int budget = config.getBlocksPerTick();
            long deadline = System.nanoTime() + config.getMaxMillisPerTick() * 1_000_000L;
            int placedThisTick = 0;

            while (cursor < blocks.size() && placedThisTick < budget
                    && System.nanoTime() < deadline) {
                GeneratedBlock gen = blocks.get(cursor++);
                int y = originY + gen.y;
                if (y < world.getMinHeight() || y >= world.getMaxHeight()) {
                    skipped++;
                    continue;
                }
                Optional<BlockData> data = resolve(gen.block);
                if (data.isEmpty()) {
                    skipped++;
                    continue;
                }
                Block block = world.getBlockAt(originX + gen.x, y, originZ + gen.z);
                undo.add(new BlockChange(block.getX(), block.getY(), block.getZ(),
                        block.getBlockData()));
                block.setBlockData(data.get(), false);
                placedThisTick++;
            }

            if (cursor >= blocks.size()) {
                finish();
                return;
            }
            if (ticks % 10 == 0) {
                int percent = (int) (cursor * 100L / blocks.size());
                player.sendActionBar(Component.text(
                        "Building... " + percent + "% (" + cursor + "/" + blocks.size() + ")",
                        NamedTextColor.AQUA));
            }
        }

        private void finish() {
            activeTasks.remove(player.getUniqueId());
            cancel();
            undoService.push(player, new UndoService.Snapshot(world.getUID(), undo));

            Component message = Component.text("Build complete! ", NamedTextColor.GREEN)
                    .append(Component.text((cursor - skipped) + " blocks in "
                            + String.format(Locale.ROOT, "%.1f", ticks / 20.0) + "s. ",
                            NamedTextColor.GRAY));
            if (skipped > 0) {
                message = message.append(Component.text(
                        skipped + " invalid blocks skipped. ", NamedTextColor.YELLOW));
            }
            message = message.append(Component.text("/vibe undo to revert.",
                    NamedTextColor.DARK_GRAY));
            player.sendMessage(message);
            player.sendActionBar(Component.text("Build complete!", NamedTextColor.GREEN));
        }
    }

    /** Restores captured block states in reverse order, same budgeting. */
    private final class RestoreTask extends BukkitRunnable {
        private final Player player;
        private final World world;
        private final List<BlockChange> changes;
        private int cursor;

        RestoreTask(Player player, World world, List<BlockChange> changes) {
            this.player = player;
            this.world = world;
            this.changes = changes;
            this.cursor = changes.size() - 1;
        }

        @Override
        public void run() {
            int budget = config.getBlocksPerTick();
            long deadline = System.nanoTime() + config.getMaxMillisPerTick() * 1_000_000L;
            int placedThisTick = 0;

            while (cursor >= 0 && placedThisTick < budget && System.nanoTime() < deadline) {
                BlockChange change = changes.get(cursor--);
                world.getBlockAt(change.x(), change.y(), change.z())
                        .setBlockData(change.previous(), false);
                placedThisTick++;
            }

            if (cursor < 0) {
                activeTasks.remove(player.getUniqueId());
                cancel();
                player.sendMessage(Component.text("Undo complete.", NamedTextColor.GREEN));
            }
        }
    }
}
