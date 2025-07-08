package vn.f19.vlo.app.dto.webrtc;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class ProcessMessagesRequest {
    @NotEmpty(message = "Message IDs cannot be empty")
    private List<UUID> messageIds;
} 