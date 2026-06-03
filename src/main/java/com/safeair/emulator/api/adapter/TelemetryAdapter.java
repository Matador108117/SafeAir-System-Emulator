package com.safeair.emulator.api.adapter;

import java.util.Map;
import java.util.UUID;

import com.safeair.emulator.api.proto.TelemetryProto;
import com.safeair.emulator.emulation.core.DeviceState;
import com.safeair.emulator.emulation.core.TelemetryPayload;

public class TelemetryAdapter {

    public byte[] toProtobuf(TelemetryPayload payload) {
        return toMessage(payload).toByteArray();
    }

    public TelemetryProto.TelemetryMessage toMessage(TelemetryPayload payload) {
        TelemetryProto.TelemetryMessage.Builder builder = TelemetryProto.TelemetryMessage.newBuilder()
                .setMessageId(UUID.randomUUID().toString())
                .setEmulatorId(payload.emulatorId())
                .setEventTimestampEpochMs(payload.timestamp().toEpochMilli())
                .setTickDurationMs(payload.tickDurationMs())
                .setQueueSize(payload.queueSize())
                .setActiveEmulatorCount(payload.activeEmulatorCount())
                .setDroppedTelemetryCount(payload.droppedTelemetryCount());

        for (Map.Entry<String, Double> sensor : payload.sensors().entrySet()) {
            builder.addSensors(TelemetryProto.SensorValue.newBuilder()
                    .setName(sensor.getKey())
                    .setValue(sensor.getValue())
                    .build());
        }

        for (Map.Entry<String, DeviceState> device : payload.devices().entrySet()) {
            TelemetryProto.DeviceStateMessage.Builder deviceBuilder = TelemetryProto.DeviceStateMessage.newBuilder()
                    .setDeviceType(device.getKey())
                    .setOn(device.getValue().isOn());
            for (Map.Entry<String, Integer> attr : device.getValue().attributes().entrySet()) {
                deviceBuilder.addAttributes(TelemetryProto.DeviceAttribute.newBuilder()
                        .setKey(attr.getKey())
                        .setValue(attr.getValue())
                        .build());
            }
            builder.addDevices(deviceBuilder.build());
        }

        builder.setRoomState(TelemetryProto.RoomStateMessage.newBuilder()
            .setTemperatureC(payload.roomState().temperature())
            .setHumidityPct(payload.roomState().humidity())
            .setCo2Ppm(payload.roomState().co2())
            .setPm25UgM3(payload.roomState().pm25())
                .setDispersionRate(payload.roomState().dispersionRate())
            .setRoomSquareMeters(payload.roomState().area())
            .setWindowCount(payload.roomState().windows())
                .build());

        return builder.build();
    }
}
