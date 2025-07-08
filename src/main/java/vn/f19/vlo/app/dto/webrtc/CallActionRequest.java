package vn.f19.vlo.app.dto.webrtc;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import vn.f19.vlo.app.common.enums.CallStatus;

import java.util.UUID;

@Data
public class CallActionRequest {
    @NotNull(message = "Call session ID is required")
    private UUID callSessionId;

    @NotNull(message = "Action is required")
    private CallStatus action; // ACCEPTED, REJECTED, ENDED

    private String sessionDescription;
} 