import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class FixedCounter {
    public static void main(String[] args) throws Exception {
        Path folder = Path.of("starter/data/2026-11-21");
        List<Path> files = new ArrayList<>();
        for (int i = 1; i <= 6; i++) files.add(folder.resolve("gw-" + i + ".csv"));

        // One thread first
        int single = 0;
        for (Path file : files)
            for (String line : Files.readAllLines(file))
                if (line.startsWith("BMC-")) single++;
        System.out.println("One thread total: " + single);

        ConcurrentHashMap<String, Integer> perCooler = new ConcurrentHashMap<>();

        for (int run = 1; run <= 10; run++) {
            AtomicInteger counter = new AtomicInteger(0);
            perCooler.clear();
            ExecutorService pool = Executors.newFixedThreadPool(6);
            for (Path file : files) {
                pool.submit(() -> {
                    try {
                        for (String line : Files.readAllLines(file)) {
                            if (line.startsWith("BMC-")) {
                                counter.incrementAndGet();
                                String cooler = line.split(",")[0];
                                perCooler.merge(cooler, 1, Integer::sum);
                            }
                        }
                    } catch (Exception e) { throw new RuntimeException(e); }
                });
            }
            pool.shutdown();
            pool.awaitTermination(1, TimeUnit.MINUTES);
            System.out.println("Fixed run " + run + ": " + counter.get());
        }

        System.out.println("\nPer cooler:");
        perCooler.entrySet().stream().sorted(Map.Entry.comparingByKey())
            .forEach(e -> System.out.println(e.getKey() + ": " + e.getValue()));
    }
}
