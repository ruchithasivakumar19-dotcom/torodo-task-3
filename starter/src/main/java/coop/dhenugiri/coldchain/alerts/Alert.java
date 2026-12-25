package coop.dhenugiri.coldchain.alerts;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;

/**
 * One alert. This class is complete.
 *
 * @param type      which rule raised it
 * @param coolerId  for example "BMC-04"
 * @param start     see docs/alert_rules.md for what start and end mean for each rule
 * @param end       see docs/alert_rules.md
 * @param detail    short text in the exact format given in docs/alert_rules.md ("" when the rule has none)
 */
public record Alert(AlertType type, String coolerId, Instant start, Instant end, String detail) {

    /** Report order: cooler ID, then start time, then alert type. */
    public static final Comparator<Alert> REPORT_ORDER = Comparator.comparing(Alert::coolerId)
            .thenComparing(Alert::start)
            .thenComparing(Alert::type);

    /** Whole minutes from start to end. */
    public long minutes() {
        return Duration.between(start, end).toMinutes();
    }
}
