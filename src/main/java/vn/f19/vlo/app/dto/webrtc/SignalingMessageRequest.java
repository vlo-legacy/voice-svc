package vn.f19.vlo.app.dto.webrtc;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import vn.f19.vlo.app.common.enums.SignalingType;

import java.util.UUID;

@Data
public class SignalingMessageRequest {
    @NotNull(message = "Call session ID is required")
    private UUID callSessionId;

    @NotNull(message = "Receiver ID is required")
    private UUID receiverId;

    @NotNull(message = "Signaling type is required")
    private SignalingType type;

    @NotNull(message = "Payload is required")
    private String payload;
} 