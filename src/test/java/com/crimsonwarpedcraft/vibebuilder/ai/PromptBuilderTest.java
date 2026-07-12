package com.crimsonwarpedcraft.vibebuilder.ai;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.crimsonwarpedcraft.vibebuilder.style.StyleLibrary;
import org.junit.jupiter.api.Test;

/** Tests for {@link PromptBuilder}. */
public class PromptBuilderTest {

    @Test
    public void systemInstructionContainsTheContractAndRules() {
        String prompt = PromptBuilder.systemInstruction("");
        assertTrue(prompt.contains("\"actions\""));
        assertTrue(prompt.contains("fill"));
        assertTrue(prompt.contains("BUILD ORDER"));
        assertTrue(prompt.contains("ARCHITECTURE RULES"));
        assertTrue(prompt.contains("BLOCK STATE CHEAT SHEET"));
        assertFalse(prompt.contains("SERVER-SPECIFIC RULES"));
    }

    @Test
    public void extraInstructionsAreAppended() {
        String prompt = PromptBuilder.systemInstruction("Never use TNT.");
        assertTrue(prompt.contains("SERVER-SPECIFIC RULES"));
        assertTrue(prompt.contains("Never use TNT."));
    }

    @Test
    public void userPromptIncludesStylePaletteAndEntrance() {
        String prompt = PromptBuilder.userPrompt(
                "a cozy cottage", "small",
                StyleLibrary.find("rustic").orElseThrow(), "rustic", "south");
        assertTrue(prompt.contains("a cozy cottage"));
        assertTrue(prompt.contains("SCALE: small"));
        assertTrue(prompt.contains("Rustic"));
        assertTrue(prompt.contains("palette"));
        assertTrue(prompt.contains("entrance on the south side"));
    }

    @Test
    public void userPromptHandlesFreeTextAndMissingStyle() {
        String freeText = PromptBuilder.userPrompt(
                "a tower", "large", null, "cyberpunk neon", null);
        assertTrue(freeText.contains("cyberpunk neon"));
        assertTrue(freeText.contains("SCALE: large"));

        String noStyle = PromptBuilder.userPrompt("a tower", "weird huge", null, "", null);
        assertTrue(noStyle.contains("builder's choice"));
        assertTrue(noStyle.contains("weird huge"));
    }
}
