package com.safeair.emulator.integration.api;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import com.safeair.emulator.api.client.ApiStorageClient;
import com.safeair.emulator.api.dto.DtoSetup;

/**
 * Integration tests for API storage setup retrieval contract.
 * 
 * @see com.safeair.emulator.api.client.ApiStorageClient
 * @see com.safeair.emulator.api.dto.DtoSetup
 */
@SpringBootTest
class ApiStorageClientIntegrationTest {
    
    private ApiStorageClient apiStorageClient;
    
    @BeforeEach
    void setUp() {
        apiStorageClient = new ApiStorageClient();
    }
    
    /**
     * Test that getSetup returns valid DtoSetup for any UUID
     */
    @Test
    void getSetup_withValidUuid_returnsValidDtoSetup() {
        // Given
        UUID testUuid = UUID.randomUUID();
        
        // When
        DtoSetup result = apiStorageClient.getSetup(testUuid);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.emulatorId()).isEqualTo(testUuid);
        assertThat(result.updateIntervalSec()).isPositive();
        assertThat(result.roomSquareMeters()).isPositive();
        assertThat(result.windowCount()).isGreaterThanOrEqualTo(0);
        assertThat(result.sensorTypes()).isNotNull();
        assertThat(result.deviceTypes()).isNotNull();
    }
    
    /**
     * Test that getSetup preserves UUID identity in returned setup
     */
    @Test
    void getSetup_preservesUuidIdentity() {
        // Given
        UUID specificUuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        
        // When
        DtoSetup result = apiStorageClient.getSetup(specificUuid);
        
        // Then
        assertThat(result.emulatorId()).isEqualTo(specificUuid);
    }
    
    /**
     * Test that getSetup returns consistent default values as per placeholder implementation
     */
    @Test
    void getSetup_returnsExpectedPlaceholderValues() {
        // Given
        UUID testUuid = UUID.randomUUID();
        
        // When
        DtoSetup result = apiStorageClient.getSetup(testUuid);
        
        // Then - Testing current placeholder implementation
        assertThat(result.updateIntervalSec()).isEqualTo(1);
        assertThat(result.roomSquareMeters()).isEqualTo(35);
        assertThat(result.windowCount()).isEqualTo(0);
        assertThat(result.sensorTypes()).containsExactly(1, 2, 3, 4);
        assertThat(result.deviceTypes()).containsExactly(1, 2, 3);
    }
    
    /**
     * Test API client contract compliance - no null return values
     */
    @Test
    void getSetup_neverReturnsNull() {
        // Given multiple different UUIDs
        UUID[] testUuids = {
            UUID.randomUUID(),
            UUID.fromString("00000000-0000-0000-0000-000000000000"),
            UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff")
        };
        
        for (UUID uuid : testUuids) {
            // When
            DtoSetup result = apiStorageClient.getSetup(uuid);
            
            // Then
            assertThat(result).isNotNull();
            assertThat(result.emulatorId()).isEqualTo(uuid);
        }
    }
}