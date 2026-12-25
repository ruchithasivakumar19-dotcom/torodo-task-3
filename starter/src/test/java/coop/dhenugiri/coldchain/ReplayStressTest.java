package coop.dhenugiri.coldchain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;

/**
 * Provided tests. They replay the real 21 November files many times. A correct, thread-safe hub
 * gives exactly the same answer every time, with 1 thread or with 6. Do not change these tests.
 */
class ReplayStressTest {

    private static final Path DAY = Path.of("data/2026-11-21");
    private static final int DATA_LINES = 11617; // non-blank lines in the six files, headers excluded

    private static String fingerprint(RunResult r) {
        assertEquals(DATA_LINES, r.summary().lines(), "every run must read every line");
        return r.summary().format() + "\n" + r.alerts() + "\n" + r.rejectedLines().size();
    }

    @Test
    void everyLineIsCountedExactlyOnce() {
        RunResult r = assertTimeoutPreemptively(Duration.ofSeconds(20), () -> new Hub(DAY).replay(6));
        RunSummary s = r.summary();
        assertEquals(6, s.files(), "files");
        assertEquals(DATA_LINES, s.lines(), "lines");
        assertEquals(s.lines(), s.readings() + s.duplicates() + s.rejected(), "lines = readings + duplicates + rejected");
        assertEquals(s.rejected(), r.rejectedLines().size(), "one rejectedLines entry per rejected line");
        assertEquals(24, s.coolers(), "coolers");
        int accepted = r.coolerStats().stream().mapToInt(CoolerStats::linesAccepted).sum();
        assertEquals(s.readings() + s.duplicates(), accepted, "cooler_stats lines_accepted adds up");
    }

    @Test
    void twentyReplaysGiveTheSameAnswer() {
        assertTimeoutPreemptively(Duration.ofSeconds(120), () -> {
            String first = fingerprint(new Hub(DAY).replay(6));
            for (int run = 2; run <= 20; run++) {
                assertEquals(first, fingerprint(new Hub(DAY).replay(6)), "run " + run + " differs from run 1");
            }
        });
    }

    @Test
    void oneThreadAndSixThreadsAgree() {
        assertTimeoutPreemptively(Duration.ofSeconds(30), () ->
                assertEquals(fingerprint(new Hub(DAY).replay(1)), fingerprint(new Hub(DAY).replay(6))));
    }
}
