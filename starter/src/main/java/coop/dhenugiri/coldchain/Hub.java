package coop.dhenugiri.coldchain;

import coop.dhenugiri.coldchain.alerts.Alert;
import coop.dhenugiri.coldchain.alerts.AlertEngine;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Replays one day of cooler telemetry: one thread per gateway file, all feeding this hub.
 *
 * <p>Keep the public API ({@code new Hub(Path)}, {@code replay(int)}) so the provided tests keep working.
 * Everything else here may be changed. Read docs/incident_note.md first.
 */
public final class Hub {

    private final Path dayFolder;

    private final Map<String, CoolerStats> stats = new HashMap<>();
    private final List<Reading> readings = new ArrayList<>();
    private final List<String> rejectedLines = new ArrayList<>();
    private int files;
    private int lines;
    private int rejected;
    private ProgressReporter progress;

    public Hub(Path dayFolder) {
        this.dayFolder = dayFolder;
    }

    /** Reads every gw-*.csv file in the day folder using a pool of {@code threads} threads. */
    public RunResult replay(int threads) throws IOException, InterruptedException {
        progress = new ProgressReporter(this);
        Thread reporter = new Thread(progress, "progress-reporter");
        reporter.setDaemon(true);
        reporter.start();

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try (DirectoryStream<Path> gatewayFiles = Files.newDirectoryStream(dayFolder, "gw-*.csv")) {
            for (Path file : gatewayFiles) {
                files++;
                pool.submit(new GatewayFileTask(file, this));
            }
        }
        pool.shutdown();
        progress.stop();

        List<Alert> alerts = new AlertEngine().evaluate(readings);
        RunSummary summary = RunSummary.of(files, lines, readings.size(), 0 /* TODO duplicates */, rejected,
                stats.size(), alerts);
        List<CoolerStats> coolerStats = new ArrayList<>(stats.values());
        coolerStats.sort(Comparator.comparing(CoolerStats::coolerId));
        return new RunResult(summary, alerts, List.copyOf(rejectedLines), coolerStats);
    }

    void countLine() {
        lines++;
    }

    void accept(Reading r) {
        CoolerStats s = stats.get(r.coolerId());
        if (s == null) {
            s = new CoolerStats(r.coolerId());
            stats.put(r.coolerId(), s);
        }
        s.record(r);
        readings.add(r);
    }

    synchronized void reject(String line, String reason) {
        rejected++;
        rejectedLines.add(reason + " | " + line);
        progress.noteRejected(reason);
    }

    synchronized int coolerCount() {
        return stats.size();
    }

    int linesSoFar() {
        return lines;
    }

    /** Latest progress line, for the operations dashboard. */
    public String progressStatus() {
        return progress == null ? "not started" : progress.status();
    }
}
