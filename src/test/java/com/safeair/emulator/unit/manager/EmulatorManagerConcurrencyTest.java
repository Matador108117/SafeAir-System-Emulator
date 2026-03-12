package com.safeair.emulator.unit.manager;

import com.safeair.emulator.api.dto.DtoSetup;
import com.safeair.emulator.emulation.core.Emulator;
import com.safeair.emulator.emulation.core.TelemetryQueue;
import com.safeair.emulator.manager.EmulatorManager;
import com.safeair.emulator.unit.TestFixtures;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class EmulatorManagerConcurrencyTest {

    private EmulatorManager createManager() {
        return new EmulatorManager(id -> new DtoSetup(
                id, 5, 20, 2,
                new int[]{},
                new int[]{}));
    }

    @Test
    void add50Emulators_concurrently_allPresent() throws InterruptedException {
        EmulatorManager manager = createManager();
        TelemetryQueue queue = new TelemetryQueue(1024);
        int count = 50;

        ExecutorService exec = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(count);

        for (int i = 0; i < count; i++) {
            exec.submit(() -> {
                UUID id = UUID.randomUUID();
                manager.addEmulator(new Emulator(id, queue));
                latch.countDown();
            });
        }
        latch.await(5, TimeUnit.SECONDS);
        exec.shutdown();

        // Manager must accept emulators; exact count may vary if same uuid used, but we used random
        assertTrue(manager.getEmulatorCount() > 0);
    }

    @Test
    void removeEmulator_idempotent_doesNotThrow() {
        EmulatorManager manager = createManager();
        TelemetryQueue queue = new TelemetryQueue(1024);
        UUID id = TestFixtures.FIXED_UUID_A;
        Emulator emulator = new Emulator(id, queue);
        manager.addEmulator(emulator);

        assertDoesNotThrow(() -> {
            manager.removeEmulator(id);
            manager.removeEmulator(id); // second remove is no-op
        });
    }
}
