package coop.dhenugiri.coldchain;

import coop.dhenugiri.coldchain.alerts.Alert;
import java.util.List;

/**
 * Everything one replay produced. This class is complete.
 *
 * @param summary        the counts
 * @param alerts         all alerts, sorted by cooler, then start time, then alert type
 * @param rejectedLines  one entry per rejected line: "reason | original line"
 * @param coolerStats    one entry per cooler, sorted by cooler ID
 */
public record RunResult(RunSummary summary, List<Alert> alerts, List<String> rejectedLines,
                        List<CoolerStats> coolerStats) {
}
