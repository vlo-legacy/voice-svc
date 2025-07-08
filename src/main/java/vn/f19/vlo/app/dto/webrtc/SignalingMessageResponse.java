package vn.f19.vlo.app.dto.webrtc;

import lombok.Data;
import vn.f19.vlo.app.common.enums.SignalingType;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class SignalingMessageResponse {
    private UUID id;
    private UUID callSessionId;
    private UUID senderId;
    private UUID receiverId;
    private SignalingType type;
    private String payload;
    private LocalDateTime timestamp;
    private Boolean processed;
} 