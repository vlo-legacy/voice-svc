package vn.f19.vlo.app.dto.webrtc;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import vn.f19.vlo.app.common.enums.CallType;

import java.util.UUID;

@Data
public class InitiateCallRequest {
    @NotNull(message = "Callee ID is required")
    private UUID calleeId;

    @NotNull(message = "Call type is required")
    private CallType callType;

    private String sessionDescription;
} 