package com.safeair.emulator.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExecutorConfig {

    @Bean(name = "emulatorManagerExecutor")
    public ExecutorService emulatorManagerExecutor() {
        return Executors.newSingleThreadExecutor(r -> new Thread(r, "emulator-manager"));
    }

    @Bean(name = "telemetryDispatcherExecutor")
    public ExecutorService telemetryDispatcherExecutor() {
        return Executors.newSingleThreadExecutor(r -> new Thread(r, "telemetry-dispatcher"));
    }
}
