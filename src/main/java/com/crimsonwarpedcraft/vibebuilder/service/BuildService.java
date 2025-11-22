package com.crimsonwarpedcraft.vibebuilder.service;

import com.crimsonwarpedcraft.vibebuilder.VibeBuilderPlugin;
import com.crimsonwarpedcraft.vibebuilder.model.GeneratedBlock;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BuildService {
    private final VibeBuilderPlugin plugin;
    private static final int BLOCKS_PER_TICK = 100;

    public BuildService(VibeBuilderPlugin plugin) {
        this.plugin = plugin;
    }

    public void build(Player player, Location origin, List<GeneratedBlock> blocks) {
        Queue<GeneratedBlock> queue = new LinkedList<>(blocks);
        int totalBlocks = blocks.size();
        player.sendMessage(Component.text("Starting build of " + totalBlocks + " blocks...", NamedTextColor.GREEN));

        new BukkitRunnable() {
            @Override
            public void run() {
                if (queue.isEmpty()) {
                    player.sendMessage(Component.text("Build complete!", NamedTextColor.GREEN));
                    cancel();
                    return;
                }

                for (int i = 0; i < BLOCKS_PER_TICK && !queue.isEmpty(); i++) {
                    GeneratedBlock genBlock = queue.poll();
                    try {
                        Material material = Material.valueOf(genBlock.material.toUpperCase());
                        Location loc = origin.clone().add(genBlock.x, genBlock.y, genBlock.z);
                        Block block = loc.getBlock();
                        block.setType(material);
                    } catch (IllegalArgumentException e) {
                        // Invalid material, skip
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}

