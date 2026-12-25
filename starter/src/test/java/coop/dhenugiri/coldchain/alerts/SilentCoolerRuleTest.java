package coop.dhenugiri.coldchain.alerts;

import static coop.dhenugiri.coldchain.TestReadings.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Provided example: this is the style we expect for your own rule tests. */
class SilentCoolerRuleTest {

    private final SilentCoolerRule rule = new SilentCoolerRule();

    @Test
    void gapOfExactlyFifteenMinutesIsNotAnAlert() {
        List<Alert> alerts = rule.evaluate("BMC-99", List.of(at("10:00", 36, 800), at("10:15", 36, 800)));
        assertEquals(List.of(), alerts);
    }

    @Test
    void gapOfSixteenMinutesIsAnAlertFromTheLastReadingToTheNextOne() {
        List<Alert> alerts = rule.evaluate("BMC-99", List.of(at("10:00", 36, 800), at("10:16", 36, 800)));
        assertEquals(1, alerts.size());
        assertEquals(at("10:00", 36, 800).at(), alerts.get(0).start());
        assertEquals(at("10:16", 36, 800).at(), alerts.get(0).end());
        assertEquals(16, alerts.get(0).minutes());
    }

    @Test
    void twoSeparateGapsGiveTwoAlerts() {
        List<Alert> alerts = rule.evaluate("BMC-99", List.of(
                at("10:00", 36, 800), at("10:30", 36, 800), at("10:32", 36, 800), at("11:00", 36, 800)));
        assertEquals(2, alerts.size());
    }
}
