package com.crimsonwarpedcraft.vibebuilder.ai;

import com.crimsonwarpedcraft.vibebuilder.model.GeneratedBlock;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * Parses the AI's JSON actions into an ordered, deduplicated block list.
 *
 * <p>Supports the current contract ({@code {"actions":[{"op":"fill",...},
 * {"op":"set",...}]}}) and the legacy flat array of
 * {@code {"x","y","z","material"}} objects. Fill regions are expanded here,
 * off the main server thread, so the build task only iterates a flat list.
 */
public final class ResponseParser {

    /** Reject obviously hallucinated coordinates beyond this magnitude. */
    private static final int MAX_COORD = 2048;

    private ResponseParser() {
    }

    /**
     * Parse outcome.
     *
     * @param blocks ordered placements, deduplicated (last write wins)
     * @param invalidActions actions skipped due to bad shape or coordinates
     * @param truncated true if the block cap stopped expansion early
     */
    public record Result(List<GeneratedBlock> blocks, int invalidActions, boolean truncated) {
    }

    /** Parses raw model output text into placements, capped at {@code maxBlocks}. */
    public static Result parse(String raw, int maxBlocks) {
        String text = extractJson(raw);
        JsonElement root;
        try {
            root = JsonParser.parseString(text);
        } catch (JsonSyntaxException e) {
            throw new IllegalArgumentException(
                    "AI returned invalid JSON: " + snippet(text), e);
        }

        JsonArray actions;
        if (root.isJsonObject() && root.getAsJsonObject().has("actions")) {
            actions = root.getAsJsonObject().getAsJsonArray("actions");
        } else if (root.isJsonArray()) {
            actions = root.getAsJsonArray();
        } else {
            throw new IllegalArgumentException(
                    "AI response has no \"actions\" array: " + snippet(text));
        }

        // Last write wins per position, but keep first-insertion order so the
        // build animates roughly in the AI's intended order.
        LinkedHashMap<Long, GeneratedBlock> placements = new LinkedHashMap<>();
        int invalid = 0;
        boolean truncated = false;

        outer:
        for (JsonElement element : actions) {
            if (!element.isJsonObject()) {
                invalid++;
                continue;
            }
            JsonObject action = element.getAsJsonObject();
            String block = readBlockId(action);
            if (block == null) {
                invalid++;
                continue;
            }

            if (action.has("from") && action.has("to")) {
                int[] from = readVec(action.get("from"));
                int[] to = readVec(action.get("to"));
                if (from == null || to == null) {
                    invalid++;
                    continue;
                }
                int minX = Math.min(from[0], to[0]);
                int maxX = Math.max(from[0], to[0]);
                int minY = Math.min(from[1], to[1]);
                int maxY = Math.max(from[1], to[1]);
                int minZ = Math.min(from[2], to[2]);
                int maxZ = Math.max(from[2], to[2]);
                for (int y = minY; y <= maxY; y++) {
                    for (int x = minX; x <= maxX; x++) {
                        for (int z = minZ; z <= maxZ; z++) {
                            if (placements.size() >= maxBlocks
                                    && !placements.containsKey(pack(x, y, z))) {
                                truncated = true;
                                break outer;
                            }
                            placements.put(pack(x, y, z), new GeneratedBlock(x, y, z, block));
                        }
                    }
                }
            } else {
                int[] pos = readSetPos(action);
                if (pos == null) {
                    invalid++;
                    continue;
                }
                if (placements.size() >= maxBlocks
                        && !placements.containsKey(pack(pos[0], pos[1], pos[2]))) {
                    truncated = true;
                    break;
                }
                placements.put(pack(pos[0], pos[1], pos[2]),
                        new GeneratedBlock(pos[0], pos[1], pos[2], block));
            }
        }

        return new Result(new ArrayList<>(placements.values()), invalid, truncated);
    }

    private static String readBlockId(JsonObject action) {
        JsonElement el = action.has("block") ? action.get("block") : action.get("material");
        if (el == null || !el.isJsonPrimitive()) {
            return null;
        }
        String block = el.getAsString().trim();
        return block.isEmpty() ? null : block;
    }

    private static int[] readSetPos(JsonObject action) {
        if (action.has("pos")) {
            return readVec(action.get("pos"));
        }
        // Legacy flat format: {"x":0,"y":0,"z":0,"material":"STONE"}
        if (action.has("x") && action.has("y") && action.has("z")) {
            try {
                int x = action.get("x").getAsInt();
                int y = action.get("y").getAsInt();
                int z = action.get("z").getAsInt();
                return inBounds(x, y, z) ? new int[] {x, y, z} : null;
            } catch (RuntimeException e) {
                return null;
            }
        }
        return null;
    }

    private static int[] readVec(JsonElement el) {
        if (el == null || !el.isJsonArray()) {
            return null;
        }
        JsonArray arr = el.getAsJsonArray();
        if (arr.size() != 3) {
            return null;
        }
        try {
            int x = arr.get(0).getAsInt();
            int y = arr.get(1).getAsInt();
            int z = arr.get(2).getAsInt();
            return inBounds(x, y, z) ? new int[] {x, y, z} : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean inBounds(int x, int y, int z) {
        return Math.abs(x) <= MAX_COORD && Math.abs(y) <= MAX_COORD && Math.abs(z) <= MAX_COORD;
    }

    private static long pack(int x, int y, int z) {
        return ((long) (x & 0x1FFFFF) << 42)
                | ((long) (y & 0x1FFFFF) << 21)
                | (z & 0x1FFFFF);
    }

    /** Strips markdown fences/preamble by slicing to the outermost JSON braces. */
    private static String extractJson(String raw) {
        String text = raw == null ? "" : raw.trim();
        int objStart = text.indexOf('{');
        int arrStart = text.indexOf('[');
        int start;
        if (objStart < 0) {
            start = arrStart;
        } else if (arrStart < 0) {
            start = objStart;
        } else {
            start = Math.min(objStart, arrStart);
        }
        int end = Math.max(text.lastIndexOf('}'), text.lastIndexOf(']'));
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private static String snippet(String text) {
        String t = text == null ? "" : text.strip();
        return t.length() <= 200 ? t : t.substring(0, 200) + "...";
    }
}
