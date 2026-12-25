package coop.dhenugiri.coldchain;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads one gateway file (for example gw-3.csv) and hands every line to the hub. */
final class GatewayFileTask implements Runnable {

    private final Path file;
    private final Hub hub;

    GatewayFileTask(Path file, Hub hub) {
        this.file = file;
        this.hub = hub;
    }

    @Override
    public void run() {
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = in.readLine(); // header
            while ((line = in.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                hub.countLine();
                try {
                    hub.accept(ReadingParser.parse(line));
                } catch (BadLineException e) {
                    hub.reject(line, e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
