package coop.dhenugiri.coldchain;

/** Where the cooler's electricity came from at the moment of the reading. This class is complete. */
public enum Power {
    /** Mains electricity. */
    GRID,
    /** The centre's diesel generator. The compressor can still run. */
    DG,
    /** No power at all. The compressor cannot run and the milk slowly warms up. */
    NONE
}
