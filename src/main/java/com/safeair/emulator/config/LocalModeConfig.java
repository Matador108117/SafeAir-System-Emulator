package com.safeair.emulator.config;

import java.util.List;
import java.util.concurrent.ExecutorService;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.safeair.emulator.abstracts.SendInfo;
import com.safeair.emulator.api.client.ApiStorageClient;
import com.safeair.emulator.api.client.Request;
import com.safeair.emulator.api.mqtt.ConsolePublisher;
import com.safeair.emulator.emulation.core.DomainConstants;
import com.safeair.emulator.emulation.core.TelemetryQueue;
import com.safeair.emulator.manager.TelemetryDispatcher;

@Configuration
public class LocalModeConfig {

    @Bean
    public TelemetryQueue telemetryQueue() {
        return new TelemetryQueue(DomainConstants.TELEMETRY_QUEUE_CAPACITY);
    }

    @Bean
    public Request requestClient() {
        return new ApiStorageClient();
    }

    @Bean
    public SendInfo consolePublisher() {
        return new ConsolePublisher();
    }

    @Bean
    public TelemetryDispatcher telemetryDispatcher(TelemetryQueue queue, SendInfo consolePublisher) {
        return new TelemetryDispatcher(queue, List.of(consolePublisher));
    }

    @Bean(initMethod = "startDispatch", destroyMethod = "stopDispatch")
    public DispatchLifecycle dispatchLifecycle(
            @Qualifier("telemetryDispatcherExecutor") ExecutorService telemetryDispatcherExecutor,
            TelemetryDispatcher telemetryDispatcher) {
        return new DispatchLifecycle(telemetryDispatcherExecutor, telemetryDispatcher);
    }

    public static class DispatchLifecycle {
        private final ExecutorService executor;
        private final TelemetryDispatcher dispatcher;

        public DispatchLifecycle(ExecutorService executor, TelemetryDispatcher dispatcher) {
            this.executor = executor;
            this.dispatcher = dispatcher;
        }

        public void startDispatch() {
            executor.submit(dispatcher);
        }

        public void stopDispatch() {
            dispatcher.stop();
            executor.shutdown();
        }
    }
}
