package coop.dhenugiri.coldchain;

/** Thrown by {@link ReadingParser} when a line breaks docs/telemetry_format.md. This class is complete. */
public class BadLineException extends Exception {

    private static final long serialVersionUID = 1L;

    public BadLineException(String reason) {
        super(reason);
    }
}
