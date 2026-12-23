package de.nuclearwinter.conduit;

/** Alles, was eine oder mehrere Leitungsarten führt. */
public interface ConduitCarrier {
    boolean carries(ConduitType type);
}
