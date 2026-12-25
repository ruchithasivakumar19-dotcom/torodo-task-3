import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class BrokenCounter {
    static int counter;

    public static void main(String[] args) throws Exception {
        Path folder = Path.of("starter/data/2026-11-21");
        List<Path> files = new ArrayList<>();
        for (int i = 1; i <= 6; i++) files.add(folder.resolve("gw-" + i + ".csv"));

        for (int run = 1; run <= 10; run++) {
            counter = 0;
            ExecutorService pool = Executors.newFixedThreadPool(6);
            for (Path file : files) {
                pool.submit(() -> {
                    try {
                        for (String line : Files.readAllLines(file)) {
                            if (line.startsWith("BMC-")) {
                                int temp = counter;
                                Thread.yield();
                                counter = temp + 1;
                            }
                        }
                    } catch (Exception e) { throw new RuntimeException(e); }
                });
            }
            pool.shutdown();
            pool.awaitTermination(1, TimeUnit.MINUTES);
            System.out.println("Broken run " + run + ": " + counter);
        }
    }
}
