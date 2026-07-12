package com.crimsonwarpedcraft.vibebuilder.style;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Registry of curated build styles. Each style pairs a block palette with
 * the techniques that make that style look right, so the AI doesn't have
 * to guess (and produce gray boxes).
 */
public final class StyleLibrary {

    private static final Map<String, BuildStyle> STYLES = new LinkedHashMap<>();

    private StyleLibrary() {
    }

    static {
        register(new BuildStyle(
                "Medieval",
                "Timber-framed Tudor village architecture with plaster and dark wood",
                Map.of(
                        "foundation", "cobblestone, mossy_cobblestone (mix ~70/30), andesite",
                        "walls", "white_terracotta (plaster), with occasional birch_planks patches",
                        "wall accent", "cracked_stone_bricks, stone_bricks near the base",
                        "frame/beams", "dark_oak_log, stripped_dark_oak_log, dark_oak_planks",
                        "roof", "dark_oak_stairs, dark_oak_planks, dark_oak_slab for the ridge",
                        "floor", "spruce_planks with dark_oak_planks borders",
                        "windows", "glass_pane, framed with spruce_trapdoor shutters",
                        "door", "spruce_door",
                        "lighting", "lantern (hanging under eaves and on fence posts)",
                        "path/garden", "gravel + cobblestone path, oak_leaves bushes, sweet_berry_bush"),
                List.of(
                        "Timber framing: dark_oak_log verticals at corners and every 3-4 blocks, "
                                + "with diagonal or X patterns of dark_oak_planks set into plaster walls",
                        "Jetty the upper floor: make it overhang the ground floor by 1 block on the "
                                + "entrance side, supported by upside-down dark_oak_stairs brackets",
                        "Steep roofs, 45 degrees or steeper, with a 1-block overhang and gable trim",
                        "Stone skirt: bottom 1-2 wall rows in cobblestone/stone_bricks, irregular "
                                + "(vary the height between 1 and 2 per column)",
                        "A cobblestone chimney rising 2 blocks past the roof ridge, topped with a "
                                + "campfire for smoke")));

        register(new BuildStyle(
                "Modern",
                "Clean minimalist architecture: flat roofs, glass walls, stacked volumes",
                Map.of(
                        "foundation", "smooth_stone, polished_deepslate",
                        "walls", "white_concrete (primary), light_gray_concrete, gray_concrete",
                        "wall accent", "black_concrete trim lines, one warm accent wall of "
                                + "stripped_oak_log or oak_planks",
                        "frame/beams", "polished_deepslate, smooth_quartz",
                        "roof", "flat: smooth_quartz_slab parapet edge over gray_concrete deck",
                        "floor", "polished_andesite or oak_planks",
                        "windows", "glass (full blocks), floor-to-ceiling panels 2-3 blocks tall",
                        "door", "dark_oak_door or a 2-wide glass entry",
                        "lighting", "sea_lantern recessed in ceilings, end_rod accents",
                        "path/garden", "smooth_stone slabs, grass_block, azalea, short hedges"),
                List.of(
                        "Compose 2-3 offset rectangular volumes of different heights, not one box",
                        "Cantilever: extend an upper volume 2-3 blocks past the lower one, no visible "
                                + "supports",
                        "Floor-to-ceiling glass: entire wall sections of glass blocks, framed in "
                                + "black_concrete",
                        "Flat roofs with a 1-high slab parapet; put a small roof terrace on one volume",
                        "Strict monochrome palette plus exactly one warm wood accent plane")));

        register(new BuildStyle(
                "Japanese",
                "Traditional Japanese architecture: dark timber, white panels, sweeping tiled roofs",
                Map.of(
                        "foundation", "polished_andesite, stone posts raising the floor 1 block",
                        "walls", "smooth_quartz or white_concrete panels between dark timber",
                        "wall accent", "dark_oak_planks lower wainscot",
                        "frame/beams", "dark_oak_log posts and horizontal beams (axis=x or z)",
                        "roof", "deepslate_tile_stairs, deepslate_tile_slab, upturned corners",
                        "floor", "bamboo_planks or smooth_sandstone (tatami tone)",
                        "windows", "glass_pane in tall narrow shoji grids with dark_oak frames",
                        "door", "dark_oak_door, wide entry under a porch",
                        "lighting", "lantern on fences (stone toro lanterns: andesite_wall + slab)",
                        "path/garden", "gravel raked garden, stepping-stone smooth_stone, "
                                + "cherry_leaves, bamboo, azalea_bush"),
                List.of(
                        "Raise the floor ~1 block on visible posts; add an engawa (wrap-around porch) "
                                + "with a railing of dark_oak fences",
                        "Wide eaves: roof overhangs walls by 2 blocks on all sides",
                        "Upturn roof corners: at each corner, step the last stair up with a slab on top",
                        "Grid the walls: vertical dark_oak_log posts every 2 blocks with white panel "
                                + "infill between them",
                        "For pagodas, stack progressively smaller floors, each with its own "
                                + "full eave ring")));

        register(new BuildStyle(
                "Nordic",
                "Viking/Scandinavian longhouse style: heavy spruce timber over a stone base",
                Map.of(
                        "foundation", "cobbled_deepslate, polished_basalt",
                        "walls", "spruce_planks, stripped_spruce_log horizontal courses",
                        "wall accent", "spruce_log corner cribbing, deepslate_bricks half-wall",
                        "frame/beams", "spruce_log (use axis=x/z for horizontal beams)",
                        "roof", "spruce_stairs (steep), dark_oak_slab trim, spruce_slab ridge",
                        "floor", "spruce_planks, coarse_dirt near the hearth",
                        "windows", "small 1x1 or 1x2 glass_pane, spruce_trapdoor shutters",
                        "door", "spruce_door, framed with stripped_spruce_log",
                        "lighting", "lantern, campfire hearth in the center, soul_lantern accents",
                        "path/garden", "cobbled_deepslate + gravel, spruce_leaves shrubs"),
                List.of(
                        "Steep A-frame roof (nearly to the ground on long sides is authentic)",
                        "Log-crib corners: stack spruce_log with alternating axis so ends cross",
                        "Stone half-height: bottom 2 rows of walls in cobbled_deepslate",
                        "Extend roof ridge beams 1-2 blocks past the gables with carved stair ends",
                        "Long rectangular footprint (roughly 2:1) with the entrance on a gable end")));

        register(new BuildStyle(
                "Desert",
                "Adobe/desert architecture: thick sandstone walls, flat roofs, shaded openings",
                Map.of(
                        "foundation", "cut_sandstone, chiseled_sandstone corners",
                        "walls", "smooth_sandstone (primary), sandstone",
                        "wall accent", "orange_terracotta and red_terracotta bands",
                        "frame/beams", "stripped_spruce_log protruding beam ends",
                        "roof", "flat: smooth_sandstone_slab deck with a 1-high sandstone parapet",
                        "floor", "terracotta, smooth_sandstone",
                        "windows", "small, high, 1x1 openings; some with no glass, just air",
                        "door", "jungle_door or open archway",
                        "lighting", "lantern, torches in wall niches",
                        "path/garden", "smooth_sandstone path, dead_bush, cactus, potted plants"),
                List.of(
                        "Thick walls: make exterior walls 2 blocks deep with window niches",
                        "Flat stacked roofs at 2-3 different heights with parapets, plus an external "
                                + "stair to the roof",
                        "Protruding beams: stripped log ends sticking 1 block out of walls just "
                                + "under the roof line",
                        "Keep windows small and high for shade; use depth, not glass, for interest",
                        "Add a dome on one volume: rings of sandstone stairs/slabs shrinking upward")));

        register(new BuildStyle(
                "Fantasy",
                "Overgrown storybook fantasy: mossy stone, teal roofs, glowing accents",
                Map.of(
                        "foundation", "cobblestone, mossy_cobblestone",
                        "walls", "stone_bricks, mossy_stone_bricks (mix ~60/40)",
                        "wall accent", "amethyst_block sparingly, moss_block patches",
                        "frame/beams", "dark_oak_log, stripped_dark_oak_log",
                        "roof", "prismarine_brick_stairs, prismarine_slab (weathered teal)",
                        "floor", "spruce_planks, moss_carpet accents",
                        "windows", "glass_pane, some round-ish (plus-shaped) openings",
                        "door", "dark_oak_door",
                        "lighting", "shroomlight tucked under eaves, lantern, glow_lichen",
                        "path/garden", "stone + moss path, flowering_azalea, vine, big mushrooms"),
                List.of(
                        "Curve and swell the walls: bow them outward 1 block at the middle height",
                        "Crooked silhouette: upper floors and roof sections tilt/overhang "
                                + "asymmetrically",
                        "Overgrowth pass at the end: moss_block/moss_carpet on roof edges, vine on "
                                + "north walls, glow_lichen in shaded spots",
                        "Twisting chimney: offset each cobblestone chimney segment by 1 block",
                        "Hide light sources (shroomlight behind trapdoors) for a magical glow")));

        register(new BuildStyle(
                "Rustic",
                "Cozy cottage-core: patchwork oak and cobble, overgrown garden charm",
                Map.of(
                        "foundation", "cobblestone, stone",
                        "walls", "oak_planks with patches of cobblestone and stone_bricks",
                        "wall accent", "mossy_cobblestone near ground",
                        "frame/beams", "oak_log, stripped_oak_log",
                        "roof", "dark_oak_stairs with patches of spruce_stairs (weathered look)",
                        "floor", "oak_planks, cobblestone hearth area",
                        "windows", "glass_pane with oak_trapdoor flowerbox holding flowers",
                        "door", "oak_door",
                        "lighting", "lantern, campfire chimney",
                        "path/garden", "path via gravel/cobble mix, oak_leaves bushes, tall flowers, "
                                + "small farm plot with wheat"),
                List.of(
                        "Patchwork texture: blend 2-3 wall materials in irregular patches, more "
                                + "stone low and more wood high",
                        "Small and asymmetric footprint (7x9 with a 3x4 side extension beats a "
                                + "10x10 square)",
                        "Chunky cobblestone chimney with campfire on top for smoke",
                        "Flowerboxes under every window: trapdoor + dirt + flowers",
                        "Let the garden hug the house: leaves, flowers, and a crooked path to "
                                + "the door")));

        register(new BuildStyle(
                "Steampunk",
                "Victorian industrial: brick, dark iron, and lots of oxidizing copper",
                Map.of(
                        "foundation", "polished_deepslate, deepslate_bricks",
                        "walls", "bricks (primary), deepslate_bricks lower storey",
                        "wall accent", "copper_block, cut_copper, exposed_copper panels",
                        "frame/beams", "dark_oak_log, polished_deepslate pilasters",
                        "roof", "oxidized_cut_copper_stairs, oxidized_cut_copper_slab",
                        "floor", "dark_oak_planks, polished_deepslate",
                        "windows", "glass_pane, tall arched 1x3 with copper trim",
                        "door", "dark_oak_door with a copper awning",
                        "lighting", "lantern on chains, redstone_lamp + lever for interiors",
                        "path/garden", "deepslate_tiles, iron_bars fencing"),
                List.of(
                        "Copper gradient: mix copper_block, exposed_copper, weathered_copper, and "
                                + "oxidized_copper so surfaces look aged unevenly",
                        "External piping: runs of lightning_rod and chain along walls and around "
                                + "corners, entering the building",
                        "Tall industrial chimney of deepslate_bricks with a cut_copper crown",
                        "Rivets and vents: copper_grate panels and stone_button rivet rows on "
                                + "large flat surfaces",
                        "Arched windows: 1x3 glass_pane topped by an upside-down stair arch")));
    }

    private static void register(BuildStyle style) {
        STYLES.put(style.name().toLowerCase(Locale.ROOT), style);
    }

    /** Fuzzy lookup: exact name first, then substring match in either direction. */
    public static Optional<BuildStyle> find(String query) {
        if (query == null || query.isBlank()) {
            return Optional.empty();
        }
        String q = query.toLowerCase(Locale.ROOT).trim();
        BuildStyle exact = STYLES.get(q);
        if (exact != null) {
            return Optional.of(exact);
        }
        return STYLES.entrySet().stream()
                .filter(e -> e.getKey().contains(q) || q.contains(e.getKey()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    /** All registered styles, in registration order. */
    public static List<BuildStyle> all() {
        return List.copyOf(STYLES.values());
    }

    /** Comma-separated display names, for chat prompts and tab completion. */
    public static String names() {
        return STYLES.values().stream()
                .map(BuildStyle::name)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }
}
