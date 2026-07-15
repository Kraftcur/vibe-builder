package com.crimsonwarpedcraft.vibebuilder.model;

/**
 * A single block placement relative to the build origin.
 *
 * <p>{@code block} is a Minecraft block id, optionally with block states, e.g. {@code
 * "oak_stairs[facing=north,half=bottom]"}. It is resolved to a {@link
 * org.bukkit.block.data.BlockData} lazily on the main thread.
 */
public final class GeneratedBlock {
  public final int blockX;
  public final int blockY;
  public final int blockZ;
  public final String block;

  /**
   * Creates a placement.
   *
   * @param blockX x offset from the origin
   * @param blockY y offset from the origin
   * @param blockZ z offset from the origin
   * @param block the block id, optionally with block states
   */
  public GeneratedBlock(int blockX, int blockY, int blockZ, String block) {
    this.blockX = blockX;
    this.blockY = blockY;
    this.blockZ = blockZ;
    this.block = block;
  }
}
