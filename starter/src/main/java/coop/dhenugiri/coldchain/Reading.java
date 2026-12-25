package coop.dhenugiri.coldchain;

import java.time.Instant;

/**
 * One cleaned reading from one bulk milk cooler. This class is complete.
 *
 * @param coolerId      for example "BMC-07"
 * @param at            the moment of the reading (an Instant has no time zone)
 * @param tempTenths    milk temperature in tenths of a degree Celsius: 3.6 C is 36. Always Celsius here.
 * @param volumeLitres  milk in the tank, whole litres
 * @param compressorOn  true when the cooling compressor was running
 * @param power         power source at that moment
 */
public record Reading(String coolerId, Instant at, int tempTenths, int volumeLitres, boolean compressorOn, Power power) {

    /** Temperature in degrees Celsius, for printing only. Compare {@link #tempTenths()} in rules. */
    public double tempC() {
        return tempTenths / 10.0;
    }
}
