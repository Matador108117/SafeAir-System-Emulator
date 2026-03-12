package com.safeair.emulator.emulation.simulation;

import java.util.UUID;

public final class EmulatorSeedStrategy {
    private EmulatorSeedStrategy() {}

    public static long seedFrom(UUID emulatorId) {
        return emulatorId.getMostSignificantBits() ^ emulatorId.getLeastSignificantBits();
    }
}
