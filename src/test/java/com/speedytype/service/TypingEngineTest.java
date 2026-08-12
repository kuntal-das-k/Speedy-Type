package com.speedytype.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TypingEngineTest {

    private TypingEngine typingEngine;

    @BeforeEach
    public void setUp() {
        typingEngine = new TypingEngine();
    }

    @Test
    public void testPerfectTypingMetrics() {
        String target = "the quick brown fox jumps over the lazy dog"; // 43 chars
        String typed = "the quick brown fox jumps over the lazy dog"; // 43 chars
        int elapsedSeconds = 30; // 0.5 minutes

        TypingEngine.Metrics metrics = typingEngine.calculateMetrics(target, typed, elapsedSeconds);

        // Raw WPM = (43 / 5) / 0.5 = 8.6 / 0.5 = 17.2 -> 17
        assertEquals(17, metrics.getRawWpm());
        assertEquals(17, metrics.getNetWpm());
        assertEquals(100.0, metrics.getAccuracy());
        assertEquals(43, metrics.getCorrectChars());
        assertEquals(0, metrics.getIncorrectChars());
    }

    @Test
    public void testTypingWithErrors() {
        String target = "hello world java app"; // 20 chars
        String typed = "hello worlx java app"; // 1 error at 'x'
        int elapsedSeconds = 12; // 0.2 minutes (12s)

        TypingEngine.Metrics metrics = typingEngine.calculateMetrics(target, typed, elapsedSeconds);

        assertEquals(19, metrics.getCorrectChars());
        assertEquals(1, metrics.getIncorrectChars());
        assertEquals(95.0, metrics.getAccuracy()); // (19/20) * 100 = 95.0%
    }

    @Test
    public void testSpeedTierDetermination() {
        assertEquals("⚡ Speed Demon", typingEngine.determineSpeedTier(110));
        assertEquals("🔥 Pro Typer", typingEngine.determineSpeedTier(85));
        assertEquals("🚀 Master Typer", typingEngine.determineSpeedTier(65));
        assertEquals("💻 Intermediate", typingEngine.determineSpeedTier(45));
        assertEquals("🌱 Novice Typer", typingEngine.determineSpeedTier(25));
    }
}
