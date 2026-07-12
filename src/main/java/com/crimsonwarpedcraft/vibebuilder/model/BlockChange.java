package com.crimsonwarpedcraft.vibebuilder.model;

import org.bukkit.block.data.BlockData;

/**
 * The previous state of a block at an absolute world position, captured
 * before a build overwrote it. Used to undo builds.
 */
public record BlockChange(int x, int y, int z, BlockData previous) {
}
