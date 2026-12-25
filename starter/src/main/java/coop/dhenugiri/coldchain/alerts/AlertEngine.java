package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Runs every alert rule for every cooler. */
public final class AlertEngine {

    private final List<AlertRule> rules = List.of(
            new WarmMilkRule(), new PowerGapRule(), new SensorStuckRule(), new SilentCoolerRule());

    /** @param readings every reading of the day, in the order the gateway threads delivered them */
    public List<Alert> evaluate(List<Reading> readings) {
        Map<String, List<Reading>> byCooler = readings.stream().collect(Collectors.groupingBy(Reading::coolerId));
        List<Alert> alerts = new ArrayList<>();
        for (Map.Entry<String, List<Reading>> e : byCooler.entrySet()) {
            for (AlertRule rule : rules) {
                alerts.addAll(rule.evaluate(e.getKey(), e.getValue()));
            }
        }
        alerts.sort(Alert.REPORT_ORDER);
        return alerts;
    }
}
