# VibeBuilder 🏗✨
An AI structure generator for PaperMC 1.21 servers. Describe what you want in
chat — VibeBuilder asks Gemini to *design* it like an architect (curated style
palettes, real building technique, block states for stairs/logs/doors), then
places it lag-free over multiple ticks.

## How it works
1. `/vibe wand` — get the wand, right-click a block to set the build origin.
   The side you're standing on becomes the entrance side.
2. `/vibe build a wizard tower with a library` — VibeBuilder asks two quick
   questions in chat (size, style), then generates and builds.
3. `/vibe undo` — didn't like it? Revert it. History keeps your last 5 builds.

## Commands
| Command | Description |
|---|---|
| `/vibe wand` | Get the origin-selection wand |
| `/vibe build <prompt>` | Generate and build a structure |
| `/vibe styles` | List the curated build styles |
| `/vibe undo` | Revert your most recent build |
| `/vibe cancel` | Stop the current build or conversation |
| `/vibe reload` | Reload config.yml (requires `vibebuilder.reload`) |

Alias: `/vb`. Using the plugin requires the `vibebuilder.use` permission
(default: op).

## Build styles
Eight curated styles ship built-in, each with a block palette and the
techniques that make the style read correctly (timber framing, roof
overhangs, copper gradients, engawa porches, ...):

**Medieval, Modern, Japanese, Nordic, Desert, Fantasy, Rustic, Steampunk**

You can also answer the style question with your own words ("cyberpunk neon",
"hobbit hole") — the AI gets general architecture rules either way — or `any`
to let it choose.

## What makes the results good
The system prompt sent to Gemini encodes actual Minecraft building craft, not
just an output format:
* **Strict build order** — clear the site with air, foundation, walls, roof,
  openings, trim, lighting, interior, landscaping.
* **Architecture rules** — no plain boxes, hollow shells, corner framing,
  70/20/10 wall texturing, 1-block roof overhangs, inset windows, lit
  interiors, asymmetry.
* **Block-state cheat sheet** — correct stair `facing`, log `axis`, door
  halves, hanging lanterns, so detail work actually renders right.
* **Fill-based output** — the AI emits `fill` regions + `set` details instead
  of one JSON entry per block, so large builds fit in the output budget.

## Performance
* Blocks are placed with **physics updates disabled** (no neighbor-update
  cascades) under a **dual budget**: max blocks *and* max milliseconds per
  tick, so builds can never stall the main thread.
* Block-state strings are parsed once and cached; fills are pre-expanded and
  deduplicated off the main thread.
* Gemini calls run fully async with JSON response mode and hard timeouts.

Tune it in `config.yml`: `build.blocks_per_tick` (default 1500) and
`build.max_millis_per_tick` (default 4 ms).

## Setup
1. Build the plugin (below) and drop the JAR from `build/libs/` into your
   Paper 1.21 server's `plugins/` folder.
2. Start the server once, then edit `plugins/VibeBuilder/config.yml`:
   set `gemini_api_key` (get one at https://aistudio.google.com/).
3. `/vibe reload` (or restart) and you're building.

`generation.extra_instructions` in config.yml lets you append your own rules
to the AI's system prompt — e.g. "Never use TNT" — without touching code.

## Building locally
```text
./gradlew build
```
JARs land in `build/libs/`. The build runs Checkstyle, SpotBugs, and JUnit
tests.

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md).
