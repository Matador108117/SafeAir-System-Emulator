package com.safeair.emulator.manager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.safeair.emulator.api.client.Request;
import com.safeair.emulator.api.dto.DtoSetup;
import com.safeair.emulator.emulation.core.Emulator;

public class EmulatorManager {
    private final Map<UUID, Emulator> emulators = new ConcurrentHashMap<>();
    private final Request requestInfo;

    public EmulatorManager(Request requestInfo) {
        this.requestInfo = requestInfo;
    }

    public void addEmulator(Emulator emulator) {
        emulators.put(emulator.uuid(), emulator);
        refreshActiveCounts();
    }

    public void removeEmulator(UUID uuid) {
        Emulator removed = emulators.remove(uuid);
        if (removed != null) {
            removed.stop();
        }
        refreshActiveCounts();
    }

    public void setupAll() {
        emulators.values().forEach(this::setup);
    }

    public void setup(UUID uuid) {
        Emulator emulator = getEmulator(uuid);
        if (emulator != null) {
            setup(emulator);
        }
    }

    private void setup(Emulator emulator) {
        DtoSetup dto = requestInfo.getSetup(emulator.uuid());
        emulator.applySetup(dto);
    }

    public void startAll() {
        emulators.values().forEach(Emulator::start);
    }

    public void stopAll() {
        emulators.values().forEach(Emulator::stop);
    }

    public Emulator getEmulator(UUID uuid) {
        return emulators.get(uuid);
    }

    public int getEmulatorCount() {
        return emulators.size();
    }

    private void refreshActiveCounts() {
        int size = emulators.size();
        emulators.values().forEach(e -> e.setActiveEmulatorCount(size));
    }
}
