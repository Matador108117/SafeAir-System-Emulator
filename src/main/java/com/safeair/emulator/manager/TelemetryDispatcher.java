package com.safeair.emulator.manager;

import com.safeair.emulator.abstracts.SendInfo;
import com.safeair.emulator.emulation.core.TelemetryPayload;
import com.safeair.emulator.emulation.core.TelemetryQueue;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class TelemetryDispatcher implements Runnable {
    private final TelemetryQueue queue;
    private final List<SendInfo> channels;
    private final AtomicBoolean running = new AtomicBoolean(true);

    public TelemetryDispatcher(TelemetryQueue queue, List<SendInfo> channels) {
        this.queue = queue;
        this.channels = channels;
    }

    public void stop() {
        running.set(false);
    }

    @Override
    public void run() {
        while (running.get()) {
            try {
                TelemetryPayload payload = queue.poll(200);
                if (payload == null) {
                    continue;
                }
                for (SendInfo channel : channels) {
                    channel.send(payload);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
