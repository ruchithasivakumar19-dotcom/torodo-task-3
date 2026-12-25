package coop.dhenugiri.coldchain;

import java.time.Instant;

/** Running statistics for one cooler, updated as lines arrive. Written to output/cooler_stats.csv. */
public final class CoolerStats {

    private final String coolerId;
    private int linesAccepted;
    private int maxTempTenths = Integer.MIN_VALUE;
    private Instant lastSeen;

    public CoolerStats(String coolerId) {
        this.coolerId = coolerId;
    }

    /** Called for every line that parsed, including duplicates. */
    public void record(Reading r) {
        linesAccepted++;
        if (r.tempTenths() > maxTempTenths) {
            maxTempTenths = r.tempTenths();
        }
        if (lastSeen == null || r.at().isAfter(lastSeen)) {
            lastSeen = r.at();
        }
    }

    public String coolerId() {
        return coolerId;
    }

    public int linesAccepted() {
        return linesAccepted;
    }

    public int maxTempTenths() {
        return maxTempTenths;
    }

    public Instant lastSeen() {
        return lastSeen;
    }
}
