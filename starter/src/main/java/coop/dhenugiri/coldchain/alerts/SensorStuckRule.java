package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.util.List;

/** SENSOR_STUCK: see docs/alert_rules.md. */
public final class SensorStuckRule implements AlertRule {

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {
        // TODO: implement the SENSOR_STUCK rule exactly as docs/alert_rules.md describes it.
        return List.of();
    }
}
