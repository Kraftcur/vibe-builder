package com.crimsonwarpedcraft.vibebuilder.style;

import java.util.List;
import java.util.Map;

/**
 * A curated architectural style: a block palette (by role) plus the building techniques that make
 * the style read correctly in-game. Both are injected into the AI prompt to steer generation.
 */
public record BuildStyle(
    String name, String description, Map<String, String> palette, List<String> techniques) {

  /** Stores immutable copies of the palette and techniques. */
  public BuildStyle {
    palette = Map.copyOf(palette);
    techniques = List.copyOf(techniques);
  }

  /** Formats the palette and techniques as prompt-ready text. */
  public String toPromptText() {
    StringBuilder sb = new StringBuilder();
    sb.append("STYLE: ").append(name).append(" — ").append(description).append('\n');
    sb.append("Use this palette (block ids by role):\n");
    palette.forEach(
        (role, blocks) -> sb.append("- ").append(role).append(": ").append(blocks).append('\n'));
    sb.append("Style techniques (apply these):\n");
    for (String technique : techniques) {
      sb.append("- ").append(technique).append('\n');
    }
    return sb.toString();
  }
}
