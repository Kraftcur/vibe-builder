package com.crimsonwarpedcraft.vibebuilder.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.crimsonwarpedcraft.vibebuilder.model.GeneratedBlock;
import org.junit.jupiter.api.Test;

/** Tests for {@link ResponseParser}. */
public class ResponseParserTest {

    @Test
    public void expandsFillsAndSets() {
        String json = """
                {"actions":[
                  {"op":"fill","from":[0,0,0],"to":[1,1,1],"block":"stone_bricks"},
                  {"op":"set","pos":[5,2,5],"block":"oak_stairs[facing=north]"}
                ]}
                """;
        ResponseParser.Result result = ResponseParser.parse(json, 1000);
        assertEquals(9, result.blocks().size());
        assertEquals(0, result.invalidActions());
        assertFalse(result.truncated());
        GeneratedBlock last = result.blocks().get(8);
        assertEquals("oak_stairs[facing=north]", last.block);
        assertEquals(5, last.x);
    }

    @Test
    public void lastWriteWinsOnOverlap() {
        String json = """
                {"actions":[
                  {"op":"fill","from":[0,0,0],"to":[2,0,0],"block":"stone"},
                  {"op":"set","pos":[1,0,0],"block":"air"}
                ]}
                """;
        ResponseParser.Result result = ResponseParser.parse(json, 1000);
        assertEquals(3, result.blocks().size());
        assertTrue(result.blocks().stream()
                .anyMatch(b -> b.x == 1 && "air".equals(b.block)));
        assertEquals(1, result.blocks().stream()
                .filter(b -> "air".equals(b.block)).count());
    }

    @Test
    public void truncatesAtBlockCap() {
        String json = """
                {"actions":[
                  {"op":"fill","from":[0,0,0],"to":[9,9,9],"block":"stone"}
                ]}
                """;
        ResponseParser.Result result = ResponseParser.parse(json, 50);
        assertEquals(50, result.blocks().size());
        assertTrue(result.truncated());
    }

    @Test
    public void skipsMalformedActionsAndHugeCoordinates() {
        String json = """
                {"actions":[
                  {"op":"set","pos":[0,0,0],"block":"stone"},
                  {"op":"set","pos":[0,0],"block":"stone"},
                  {"op":"set","pos":[999999,0,0],"block":"stone"},
                  {"op":"set","pos":[1,0,0]}
                ]}
                """;
        ResponseParser.Result result = ResponseParser.parse(json, 1000);
        assertEquals(1, result.blocks().size());
        assertEquals(3, result.invalidActions());
    }

    @Test
    public void stripsMarkdownFences() {
        String json = "```json\n{\"actions\":[{\"op\":\"set\",\"pos\":[0,0,0],"
                + "\"block\":\"stone\"}]}\n```";
        ResponseParser.Result result = ResponseParser.parse(json, 1000);
        assertEquals(1, result.blocks().size());
    }

    @Test
    public void supportsLegacyFlatArrayFormat() {
        String json = "[{\"x\":1,\"y\":2,\"z\":3,\"material\":\"STONE\"}]";
        ResponseParser.Result result = ResponseParser.parse(json, 1000);
        assertEquals(1, result.blocks().size());
        GeneratedBlock block = result.blocks().get(0);
        assertEquals(1, block.x);
        assertEquals(2, block.y);
        assertEquals(3, block.z);
        assertEquals("STONE", block.block);
    }

    @Test
    public void rejectsNonJson() {
        assertThrows(IllegalArgumentException.class,
                () -> ResponseParser.parse("I cannot build that.", 1000));
    }
}
