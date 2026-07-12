package com.crimsonwarpedcraft.vibebuilder.style;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests for {@link StyleLibrary}. */
public class StyleLibraryTest {

    @Test
    public void findsStylesByFuzzyName() {
        assertEquals("Medieval", StyleLibrary.find("medieval").orElseThrow().name());
        assertEquals("Medieval", StyleLibrary.find("Medieval castle vibes").orElseThrow().name());
        assertEquals("Japanese", StyleLibrary.find("japan").orElseThrow().name());
        assertTrue(StyleLibrary.find("brutalist").isEmpty());
        assertTrue(StyleLibrary.find("").isEmpty());
        assertTrue(StyleLibrary.find(null).isEmpty());
    }

    @Test
    public void everyStyleIsPromptReady() {
        assertFalse(StyleLibrary.all().isEmpty());
        for (BuildStyle style : StyleLibrary.all()) {
            assertFalse(style.palette().isEmpty(), style.name() + " has no palette");
            assertTrue(style.palette().containsKey("walls"),
                    style.name() + " palette missing walls");
            assertTrue(style.palette().containsKey("roof"),
                    style.name() + " palette missing roof");
            assertFalse(style.techniques().isEmpty(), style.name() + " has no techniques");
            String prompt = style.toPromptText();
            assertTrue(prompt.contains(style.name()));
            assertTrue(prompt.contains("palette"));
        }
    }
}
