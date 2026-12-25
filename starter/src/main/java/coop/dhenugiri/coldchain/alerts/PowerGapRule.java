package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.util.List;

/** POWER_GAP: see docs/alert_rules.md. */
public final class PowerGapRule implements AlertRule {

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {
        // TODO: implement the POWER_GAP rule exactly as docs/alert_rules.md describes it.
        return List.of();
    }
}
