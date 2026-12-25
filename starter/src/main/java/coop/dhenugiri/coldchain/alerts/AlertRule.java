package coop.dhenugiri.coldchain.alerts;

import coop.dhenugiri.coldchain.Reading;
import java.util.List;

/** One alert rule from docs/alert_rules.md. This interface is complete. */
public interface AlertRule {

    /**
     * Finds every alert of this rule for one cooler.
     *
     * @param coolerId     the cooler
     * @param timeOrdered  that cooler's readings for the day: duplicates already removed, oldest first
     * @return the alerts, oldest first (an empty list if there are none)
     */
    List<Alert> evaluate(String coolerId, List<Reading> timeOrdered);
}
