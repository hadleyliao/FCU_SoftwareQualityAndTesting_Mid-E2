package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PlayByPlayAnnouncerTest {

    // 題目4: extractRuns() 測試
    @Test
    public void testExtractRuns_WithRuns() {
        assertEquals(1, PlayByPlayAnnouncer.extractRuns("2B 1R"));
    }

    @Test
    public void testExtractRuns_NoRuns() {
        assertEquals(0, PlayByPlayAnnouncer.extractRuns("K"));
    }

    @Test
    public void testExtractRuns_MultipleRuns() {
        assertEquals(4, PlayByPlayAnnouncer.extractRuns("HR 4R"));
    }

    @Test
    public void testExtractRuns_InvalidFormat() {
        assertEquals(0, PlayByPlayAnnouncer.extractRuns("R4"));
    }

    // 題目5: getInningSummary 測試
    @Test
    public void testGetInningSummary_NormalFlow() {
        String[] events = {"BB", "1B", "K", "2B 2R", "F8", "6-3"};
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events);
        assertEquals(2, summary.getRuns(), "Expected 2 runs");
        assertEquals(2, summary.getHits(), "Expected 2 hits");
        assertEquals(3, summary.getOuts(), "Expected 3 outs");
        assertEquals(2, summary.getLeftOnBase(), "Expected 2 LOB");
    }

    @Test
    public void testGetInningSummary_HomeRun() {
        String[] events = {"HR"};
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events);
        assertEquals(1, summary.getRuns());
        assertEquals(1, summary.getHits());
        assertEquals(0, summary.getOuts());
        assertEquals(0, summary.getLeftOnBase());
    }

    @Test
    public void testGetInningSummary_ThreeUp_ThreeDown() {
        String[] events = {"K", "F8", "5-3"};
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events);
        assertEquals(0, summary.getRuns());
        assertEquals(0, summary.getHits());
        assertEquals(3, summary.getOuts());
        assertEquals(0, summary.getLeftOnBase());
    }

    @Test
    public void testGetInningSummary_EmptyArray() {
        String[] events = {};
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events);
        assertEquals(0, summary.getRuns());
        assertEquals(0, summary.getHits());
        assertEquals(0, summary.getOuts());
        assertEquals(0, summary.getLeftOnBase());
    }

    @Test
    public void testGetInningSummary_InvalidFormat() {
        String[] events = {"XYZ"};
        InningSummary summary = PlayByPlayAnnouncer.getInningSummary(events);
        assertEquals(0, summary.getRuns());
        assertEquals(0, summary.getHits());
        assertEquals(0, summary.getOuts());
        assertEquals(0, summary.getLeftOnBase());
        assertTrue(summary.getDetailLog().contains("[Error] Invalid event format"));
    }
}

