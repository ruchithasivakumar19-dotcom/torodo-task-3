package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * SILENT_COOLER: two readings in a row more than 15 minutes apart.
 * This rule is complete and correct. Use it as the pattern for the other three.
 */
public final class SilentCoolerRule implements AlertRule {

    static final Duration LIMIT = Duration.ofMinutes(15);

    @Override
    public List<Alert> evaluate(String coolerId, List<Reading> timeOrdered) {
        List<Alert> alerts = new ArrayList<>();
        for (int i = 1; i < timeOrdered.size(); i++) {
            Reading before = timeOrdered.get(i - 1);
            Reading after = timeOrdered.get(i);
            if (Duration.between(before.at(), after.at()).compareTo(LIMIT) > 0) {
                alerts.add(new Alert(AlertType.SILENT_COOLER, coolerId, before.at(), after.at(), ""));
            }
        }
        return alerts;
    }
}
