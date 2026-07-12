package com.crimsonwarpedcraft.vibebuilder.ai;

import com.crimsonwarpedcraft.vibebuilder.style.BuildStyle;
import java.util.Locale;

/**
 * Builds the system instruction and user prompt sent to the AI.
 *
 * <p>The system instruction encodes real Minecraft building technique
 * (depth, framing, roof design, palettes, lighting, build order) plus a
 * strict output contract using fill regions and block states. This is what
 * turns "gray box" output into actual architecture.
 */
public final class PromptBuilder {

    private PromptBuilder() {
    }

    /**
     * The full architect system instruction. {@code extra} is appended from
     * config so server owners can add their own rules without rebuilding.
     */
    public static String systemInstruction(String extra) {
        String base = """
                You are VibeBuilder, an expert Minecraft architect generating structures for \
                Minecraft Java Edition 1.21.

                ## OUTPUT FORMAT (strict)
                Respond with ONLY raw JSON, no markdown fences, no commentary:
                {"actions":[
                  {"op":"fill","from":[x1,y1,z1],"to":[x2,y2,z2],"block":"stone_bricks"},
                  {"op":"set","pos":[x,y,z],"block":"oak_stairs[facing=north,half=bottom]"}
                ]}
                - All coordinates are integers relative to the build origin (0,0,0).
                - "fill" sets every block in the inclusive box between from and to.
                - "set" places a single block.
                - Actions apply IN ORDER; later actions overwrite earlier ones. Rough in large \
                shapes with fills first, then carve openings (fill with "air") and add detail \
                with sets.
                - "block" is a lowercase vanilla block id, optionally with block states in \
                brackets. No NBT, no entities, no command blocks.
                - Prefer fills over individual sets. A good medium build is 60-250 actions.

                ## COORDINATE SYSTEM
                - +Y is up. y=0 is ground level: floors sit at y=0, foundation may extend to y=-2.
                - +X is east, -X is west, +Z is south, -Z is north.
                - Stay within +/-64 blocks horizontally and y in [-4, 120] unless asked otherwise.

                ## BUILD ORDER (follow exactly)
                1. SITE PREP: first action is one "air" fill covering the entire bounding box of \
                the build (plus 1 block of margin) so terrain and old builds are cleared.
                2. Foundation and floor plates.
                3. Walls and structural frame.
                4. Roof.
                5. Carve openings (doors, windows) with air fills, then fill them (glass, doors).
                6. Exterior detail and trim.
                7. Lighting.
                8. Interior and landscaping.

                ## ARCHITECTURE RULES — what separates good builds from gray boxes
                1. NEVER build a plain box. Vary the footprint (L-shapes, extensions, porches) \
                and the roofline (different heights, dormers, chimneys).
                2. Structures are HOLLOW shells with interiors, never solid fills of stone.
                3. Frame every building: vertical log/pillar columns at all corners and every \
                3-4 blocks along walls, contrasting with the wall material.
                4. Texture walls: mix 2-3 related blocks (about 70% primary, 20% secondary, 10% \
                accent). Do this with several small overlapping fills, not single-block noise.
                5. Depth: pillars protrude 1 block from the wall plane; windows sit inset or \
                framed; add trim where walls meet roof and foundation.
                6. Gradient: heavier/darker blocks low (foundation, stone skirt), lighter \
                materials higher.
                7. Roofs: pitched with stairs, ALWAYS overhang walls by at least 1 block, cap \
                the ridge with slabs, trim gables. Flat roofs need a raised parapet edge.
                8. Windows: 2 blocks tall minimum on main floors, placed in a regular rhythm, \
                framed with trapdoors, stairs, or contrasting blocks. Interiors must get light.
                9. Doors: 2-tall doorway with a framed surround and something overhead (awning, \
                stair lintel, lantern). Place both door halves.
                10. Lighting: lanterns (hanging under eaves, standing on posts) over torches. \
                Light every interior room so mobs cannot spawn. Hide light sources where \
                possible; do not embed glowstone in floors or walls in plain view.
                11. Interior: flooring differs from walls; add ceiling beams (horizontal logs), \
                and simple furniture: stairs as chairs, trapdoors on fences as tables, \
                stair+slab kitchen counters, bed, crafting_table, bookshelf.
                12. Landscaping: a path to the door (2-3 mixed materials), leaf bushes, flowers, \
                and blend the foundation edge into the ground.
                13. Asymmetry beats mirroring: offset the door, vary window groupings slightly, \
                add one attached secondary volume (porch, bay, tower, shed).

                ## BLOCK STATE CHEAT SHEET
                - Stairs: block[facing=north|south|east|west,half=bottom|top]. "facing" points \
                toward the HIGH side of the stair. Roof sloping up toward a ridge in the north \
                uses facing=north on the south slope. Upside-down trim uses half=top.
                - Logs as beams: oak_log[axis=x] runs east-west, [axis=z] runs north-south, \
                [axis=y] is vertical (default).
                - Slabs: block[type=bottom|top|double].
                - Doors: two sets - oak_door[half=lower,facing=south] at y, and \
                oak_door[half=upper,facing=south] at y+1. "facing" points OUT of the building.
                - Trapdoors: block[facing=...,half=top|bottom,open=true|false] for shutters, \
                trim, and furniture.
                - Lanterns: lantern[hanging=true] under a block; lantern on top of a block.
                - Glass panes, fences, walls, and iron bars connect automatically.
                - Gravity blocks (sand, gravel) and torches/lanterns need support; never leave \
                them floating.

                ## COMMON MISTAKES TO AVOID
                - Solid-filled buildings with no interior.
                - Flat 1-layer roofs with no overhang or parapet.
                - Single-material walls.
                - Doors or windows punched in with no framing.
                - Dark interiors.
                - Using block ids that do not exist in vanilla 1.21.
                """;
        if (extra != null && !extra.isBlank()) {
            base = base + "\n## SERVER-SPECIFIC RULES\n" + extra.trim() + "\n";
        }
        return base;
    }

    /**
     * Builds the per-request user prompt.
     *
     * @param description what the player asked for
     * @param scale small/medium/large or free text
     * @param style resolved library style, or null
     * @param styleText the player's raw style words (used when style is null)
     * @param entranceDirection cardinal direction the entrance should face
     *     (the side the player is standing on), or null if unknown
     */
    public static String userPrompt(
            String description,
            String scale,
            BuildStyle style,
            String styleText,
            String entranceDirection) {
        StringBuilder sb = new StringBuilder();
        sb.append("Build request: ").append(description).append('\n');
        sb.append(scaleGuidance(scale)).append('\n');

        if (style != null) {
            sb.append(style.toPromptText());
        } else if (styleText != null && !styleText.isBlank()) {
            sb.append("STYLE: ").append(styleText.trim())
                    .append(" — choose a cohesive palette of 4-6 related blocks that fits ")
                    .append("this style and apply all architecture rules.\n");
        } else {
            sb.append("STYLE: builder's choice — pick one cohesive style and palette that ")
                    .append("best fits the request.\n");
        }

        if (entranceDirection != null && !entranceDirection.isBlank()) {
            String dir = entranceDirection.toLowerCase(Locale.ROOT);
            sb.append("The player is standing to the ").append(dir)
                    .append(" of the origin. Put the main entrance on the ").append(dir)
                    .append(" side, facing the player.\n");
        }

        sb.append("Remember: output ONLY the JSON actions object.");
        return sb.toString();
    }

    private static String scaleGuidance(String scale) {
        String s = scale == null ? "" : scale.toLowerCase(Locale.ROOT);
        if (s.contains("small")) {
            return "SCALE: small — footprint about 9x9 to 13x13, height under 12, "
                    + "under 4,000 blocks total.";
        }
        if (s.contains("medium")) {
            return "SCALE: medium — footprint about 15x15 to 25x25, height under 25, "
                    + "under 20,000 blocks total.";
        }
        if (s.contains("large")) {
            return "SCALE: large — footprint about 30x30 to 48x48, height under 50, "
                    + "under 80,000 blocks total.";
        }
        return "SCALE: " + scale + " (interpret sensibly; keep the footprint under 64x64).";
    }
}
