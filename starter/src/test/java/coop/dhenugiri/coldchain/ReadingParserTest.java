package coop.dhenugiri.coldchain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/** Provided tests for docs/telemetry_format.md. Do not change them. */
class ReadingParserTest {

    private static Instant ist(String localDateTime) {
        return OffsetDateTime.parse(localDateTime + "+05:30").toInstant();
    }

    @Test
    void parsesAnIndiaTimeLine() throws BadLineException {
        Reading r = ReadingParser.parse("BMC-07,2026-11-21T10:02:00+05:30,4.6,C,1204,ON,GRID");
        assertEquals("BMC-07", r.coolerId());
        assertEquals(ist("2026-11-21T10:02:00"), r.at());
        assertEquals(46, r.tempTenths());
        assertEquals(1204, r.volumeLitres());
        assertTrue(r.compressorOn());
        assertEquals(Power.GRID, r.power());
    }

    @Test
    void utcLineIsTheSameMomentAsTheIndiaTimeLine() throws BadLineException {
        Reading utc = ReadingParser.parse("BMC-17,2026-11-20T23:32:00Z,3.5,C,267,ON,GRID");
        Reading ist = ReadingParser.parse("BMC-17,2026-11-21T05:02:00+05:30,3.5,C,267,ON,GRID");
        assertEquals(ist.at(), utc.at());
    }

    @Test
    void parsesEpochSecondsAndFahrenheit() throws BadLineException {
        Reading r = ReadingParser.parse("BMC-21,1795217400,38.7,F,383,ON,GRID");
        assertEquals(ist("2026-11-21T05:00:00"), r.at());
        assertEquals(37, r.tempTenths(), "38.7 F is 3.72 C, which rounds to 3.7 C");
    }

    @Test
    void fahrenheitRoundsHalfUpToOneDecimalCelsius() throws BadLineException {
        assertEquals(44, ReadingParser.parse("BMC-21,1795217400,39.9,F,383,ON,GRID").tempTenths(), "39.9 F = 4.39 C");
        assertEquals(320, ReadingParser.parse("BMC-21,1795217400,89.6,F,383,ON,GRID").tempTenths(), "89.6 F = 32.0 C");
    }

    @TestFactory
    Stream<DynamicTest> badLinesAreRejectedWithBadLineException() {
        return Stream.of(
                "BMC-03,2026-11-21T07:14:00+05:30,4.",
                "BMC-01,2026-11-21T09:20:00+05:30,ERR,C,812,ON,GRID",
                "BMC-06,2026-11-21T08:02:00+05:30,9.4,C,-,ON,GRID",
                ",2026-11-21T08:04:00+05:30,9.1,C,655,ON,GRID",
                "###### buffer overflow ######",
                "BMC-11,2026-11-21T06:40:00+05:30,3.6,K,701,OFF,GRID",
                "BMC-14,2026-11-21T10:10:00+05:30,85.0,C,1290,ON,GRID",
                "BMC-15,2026-11-21T10:12:00+05:30,7.7,C,1488,1,GRID",
                "BMC-18,2026-11-20T23:40:00Z,3.7,C,402,OFF,MAINS",
                "BMC-19,2026-11-21 07:20:00,11.2,C,940,ON,GRID",
                "BMC-7,2026-11-21T13:00:00+05:30,3.5,C,1100,OFF,GRID",
                "BMC-22,2026-11-21T08:30:00+05:30,12.0,C,980,ON,GRID,EXTRA",
                "BMC-23,2026-11-21T08:32:00+05:30,nan,C,1010,ON,GRID",
                "BMC-07,2026-11-21T11:44:00+05:30,3.4,C,1.5e3,OFF,GRID",
                "BMC-02,2026-11-21T11:44:00+05:30,3.4,C,812,OFF,",
                "BMC-02,2026-11-21T11:44:00+05:30,3.4,C,812,OFF,GRID,")
            .map(line -> DynamicTest.dynamicTest(line, () ->
                    assertThrows(BadLineException.class, () -> ReadingParser.parse(line))));
    }

    @Test
    void parserGivesTheSameAnswersWhenEightThreadsUseItAtOnce() throws Exception {
        List<String> lines = new ArrayList<>();
        List<Instant> expected = new ArrayList<>();
        for (int i = 0; i < 2000; i++) {
            int minute = i % 960;
            String hh = String.format("%02d", 5 + minute / 60);
            String mm = String.format("%02d", minute % 60);
            lines.add("BMC-01,2026-11-" + (10 + i % 15) + "T" + hh + ":" + mm + ":00+05:30,3.6,C,500,ON,GRID");
            expected.add(ist("2026-11-" + (10 + i % 15) + "T" + hh + ":" + mm + ":00"));
        }
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<List<Instant>>> results = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                results.add(pool.submit(() -> {
                    List<Instant> got = new ArrayList<>();
                    for (String line : lines) {
                        got.add(ReadingParser.parse(line).at());
                    }
                    return got;
                }));
            }
            for (Future<List<Instant>> f : results) {
                assertEquals(expected, f.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
