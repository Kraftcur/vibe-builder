package com.crimsonwarpedcraft.vibebuilder.model;

/**
 * A single block placement relative to the build origin.
 *
 * <p>{@code block} is a Minecraft block id, optionally with block states,
 * e.g. {@code "oak_stairs[facing=north,half=bottom]"}. It is resolved to a
 * {@link org.bukkit.block.data.BlockData} lazily on the main thread.
 */
public final class GeneratedBlock {
    public final int x;
    public final int y;
    public final int z;
    public final String block;

    public GeneratedBlock(int x, int y, int z, String block) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.block = block;
    }
}
