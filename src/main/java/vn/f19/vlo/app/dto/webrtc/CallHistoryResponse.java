package vn.f19.vlo.app.dto.webrtc;

import lombok.Data;
import vn.f19.vlo.app.common.enums.CallStatus;
import vn.f19.vlo.app.common.enums.CallType;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class CallHistoryResponse {
    private UUID callSessionId;
    private UUID callerId;
    private UUID calleeId;
    private CallType callType;
    private CallStatus status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long duration;
    private Boolean isIncoming;
} 