package coop.dhenugiri.coldchain;

import coop.dhenugiri.coldchain.alerts.Alert;
import coop.dhenugiri.coldchain.alerts.AlertType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The numbers for one replay. This class is complete. Keep {@link #format()} exactly as it is:
 * the tests and the reviewer compare this line character by character.
 *
 * @param files       gateway files read
 * @param lines       non-blank data lines read (headers not counted)
 * @param readings    unique readings kept (one per cooler per moment)
 * @param duplicates  lines that parsed but repeat a cooler and moment already kept
 * @param rejected    lines that broke docs/telemetry_format.md
 * @param coolers     distinct coolers with at least one reading
 */
public record RunSummary(int files, int lines, int readings, int duplicates, int rejected, int coolers,
                         Map<AlertType, Integer> alertCounts) {

    public static RunSummary of(int files, int lines, int readings, int duplicates, int rejected, int coolers,
                                List<Alert> alerts) {
        Map<AlertType, Integer> counts = new EnumMap<>(AlertType.class);
        for (AlertType t : AlertType.values()) {
            counts.put(t, 0);
        }
        for (Alert a : alerts) {
            counts.merge(a.type(), 1, Integer::sum);
        }
        return new RunSummary(files, lines, readings, duplicates, rejected, coolers, counts);
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        sb.append("files=").append(files).append(" lines=").append(lines).append(" readings=").append(readings)
                .append(" duplicates=").append(duplicates).append(" rejected=").append(rejected)
                .append(" coolers=").append(coolers);
        for (AlertType t : AlertType.values()) {
            sb.append(' ').append(t.name()).append('=').append(alertCounts.getOrDefault(t, 0));
        }
        return sb.toString();
    }
}
