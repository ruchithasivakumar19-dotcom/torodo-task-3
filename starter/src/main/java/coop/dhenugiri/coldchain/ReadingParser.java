package coop.dhenugiri.coldchain;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Turns one CSV line from a gateway file into a {@link Reading}.
 *
 * <p>Written by a previous intern. It works for most lines when you test it on its own.
 * Read docs/telemetry_format.md: it does not yet follow all of it, and it is called
 * by several gateway threads at the same time.
 */
public final class ReadingParser {

    // One shared formatter for every thread, to save memory.
    private static final SimpleDateFormat ISO = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");

    private ReadingParser() {
    }

    public static Reading parse(String line) throws BadLineException {
        String[] p = line.split(",");
        if (p.length != 7) {
            throw new BadLineException("expected 7 columns but found " + p.length);
        }
        String coolerId = p[0].trim();
        if (!coolerId.matches("BMC-\\d{2}")) {
            throw new BadLineException("bad cooler id: " + coolerId);
        }

        Date when;
        try {
            when = ISO.parse(p[1].trim());
        } catch (ParseException e) {
            throw new BadLineException("bad timestamp: " + p[1]);
        }

        String unit = p[3].trim();
        if (!unit.equals("C")) {
            // TODO: one cooler model reports in Fahrenheit. See docs/telemetry_format.md.
            throw new BadLineException("unsupported unit: " + unit);
        }
        int tempTenths = (int) Math.round(Double.parseDouble(p[2].trim()) * 10);
        int volume = Integer.parseInt(p[4].trim());
        boolean compressorOn = p[5].trim().equals("ON");
        Power power = Power.valueOf(p[6].trim());

        return new Reading(coolerId, when.toInstant(), tempTenths, volume, compressorOn, power);
    }
}
