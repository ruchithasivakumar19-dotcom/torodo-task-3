package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.util.List;

/** WARM_MILK: see docs/alert_rules.md. */
public final class WarmMilkRule implements AlertRule {

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {
        // TODO: implement the WARM_MILK rule exactly as docs/alert_rules.md describes it.
        return List.of();
    }
}
