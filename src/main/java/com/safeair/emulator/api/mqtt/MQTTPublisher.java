package com.safeair.emulator.api.mqtt;

import com.safeair.emulator.abstracts.SendInfo;

public class MQTTPublisher extends SendInfo implements Subject {
    @Override
    public void send(Object data) {
        publish("safeair/telemetry", data);
    }

    @Override
    public void publish(String topic, Object payload) {
        // Placeholder for future broker integration.
    }
}
