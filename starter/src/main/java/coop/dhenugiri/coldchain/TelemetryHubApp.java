package coop.dhenugiri.coldchain;

import coop.dhenugiri.coldchain.alerts.Alert;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Command-line tool: replays one day folder and writes the results.
 *
 * <pre>
 *   mvn -q compile exec:java -Dexec.args="data/2026-11-21 output"
 * </pre>
 *
 * Writes output/summary.txt, output/alerts.csv, output/cooler_stats.csv and output/rejected.txt.
 * This class is complete.
 */
public final class TelemetryHubApp {

    /** India Standard Time, used for every time written to a file. */
    public static final ZoneOffset IST = ZoneOffset.ofHoursMinutes(5, 30);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX");

    private TelemetryHubApp() {
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length != 2) {
            System.err.println("usage: TelemetryHubApp <day folder> <output folder>");
            System.exit(2);
        }
        Path out = Path.of(args[1]);
        Files.createDirectories(out);

        RunResult result = new Hub(Path.of(args[0])).replay(6);

        Files.writeString(out.resolve("summary.txt"), result.summary().format() + System.lineSeparator(),
                StandardCharsets.UTF_8);
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve("alerts.csv"), StandardCharsets.UTF_8))) {
            w.println("alert,cooler_id,start,end,minutes,detail");
            for (Alert a : result.alerts()) {
                w.println(String.join(",", a.type().name(), a.coolerId(), TIME.format(a.start().atOffset(IST)),
                        TIME.format(a.end().atOffset(IST)), String.valueOf(a.minutes()), a.detail()));
            }
        }
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve("cooler_stats.csv"), StandardCharsets.UTF_8))) {
            w.println("cooler_id,lines_accepted,max_temp_c,last_seen");
            for (CoolerStats s : result.coolerStats()) {
                w.println(s.coolerId() + "," + s.linesAccepted() + "," + (s.maxTempTenths() / 10.0) + ","
                        + (s.lastSeen() == null ? "" : TIME.format(s.lastSeen().atOffset(IST))));
            }
        }
        Files.write(out.resolve("rejected.txt"), result.rejectedLines(), StandardCharsets.UTF_8);
        System.out.println(result.summary().format());
    }
}
