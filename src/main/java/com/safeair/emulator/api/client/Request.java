package com.safeair.emulator.api.client;

import com.safeair.emulator.api.dto.DtoSetup;
import java.util.UUID;

public interface Request {
    DtoSetup getSetup(UUID uuid);
}
