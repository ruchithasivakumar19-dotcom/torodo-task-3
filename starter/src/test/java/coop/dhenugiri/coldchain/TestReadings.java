package coop.dhenugiri.coldchain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

/** Helper for building small hand-made reading sequences in tests. This class is complete. */
public final class TestReadings {

    public static final LocalDate DAY = LocalDate.of(2026, 11, 21);
    public static final ZoneOffset IST = ZoneOffset.ofHoursMinutes(5, 30);

    private TestReadings() {
    }

    /**
     * A reading on 21 November 2026, India time.
     *
     * @param time        "HH:mm", for example "10:02"
     * @param tempTenths  45 means 4.5 C
     */
    public static Reading at(String coolerId, String time, int tempTenths, int volumeLitres, boolean compressorOn,
                             Power power) {
        return new Reading(coolerId, DAY.atTime(LocalTime.parse(time)).atOffset(IST).toInstant(),
                tempTenths, volumeLitres, compressorOn, power);
    }

    /** Shortcut: cooler BMC-99, compressor on, grid power. */
    public static Reading at(String time, int tempTenths, int volumeLitres) {
        return at("BMC-99", time, tempTenths, volumeLitres, true, Power.GRID);
    }

    /** Shortcut: cooler BMC-99, compressor off, given power source. */
    public static Reading at(String time, int tempTenths, int volumeLitres, Power power) {
        return at("BMC-99", time, tempTenths, volumeLitres, power != Power.NONE, power);
    }
}
