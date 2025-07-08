package vn.f19.vlo.app.controller.v1;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.vlo.app.dto.webrtc.*;
import vn.f19.vlo.app.dto.webrtc.ProcessMessagesRequest;
import vn.f19.vlo.app.service.WebRTCService;
import vn.f19.vlo.app.service.WebSocketNotificationService;
import vn.f19.vlo.fw.utils.SecurityUtils;
import vn.f19.vlo.fw.web.rest.base.BaseResponse;
import vn.f19.vlo.app.domain.entity.CallSession;
import vn.f19.vlo.app.common.enums.CallType;
import vn.f19.vlo.app.common.enums.CallStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/v1/webrtc")
@RequiredArgsConstructor
@CrossOrigin("*")
@Tag(name = "WebRTC", description = "WebRTC Voice Call API")
public class WebRTCController {
    
    private final WebRTCService webRTCService;
    private final WebSocketNotificationService webSocketNotificationService;

    @PostMapping("/call/initiate")
    @Operation(
        summary = "Initiate a voice call",
        description = "Start a new voice call to another user"
    )
    public BaseResponse<CallResponse> initiateCall(
            @Valid @RequestBody InitiateCallRequest request) {
        log.info("Request to initiate call to user: {}", request.getCalleeId());
        
        UUID callerId = SecurityUtils.getCurrentUserId();
        CallResponse response = webRTCService.initiateCall(callerId, request);
        
        return BaseResponse.ok(response);
    }

    @PostMapping("/call/action")
    @Operation(
        summary = "Perform call action",
        description = "Accept, reject, or end a call"
    )
    public BaseResponse<CallResponse> handleCallAction(
            @Valid @RequestBody CallActionRequest request) {
        log.info("Request to handle call action: {} for session: {}", request.getAction(), request.getCallSessionId());
        
        UUID userId = SecurityUtils.getCurrentUserId();
        CallResponse response = webRTCService.handleCallAction(userId, request);
        
        return BaseResponse.ok(response);
    }

    @PostMapping("/signaling/send")
    @Operation(
        summary = "Send WebRTC signaling message",
        description = "Send offer, answer, or ICE candidate to peer"
    )
    public BaseResponse<SignalingMessageResponse> sendSignalingMessage(
            @Valid @RequestBody SignalingMessageRequest request) {
        log.info("Request to send signaling message type: {} for session: {}", request.getType(), request.getCallSessionId());
        
        UUID senderId = SecurityUtils.getCurrentUserId();
        SignalingMessageResponse response = webRTCService.sendSignalingMessage(senderId, request);
        
        return BaseResponse.ok(response);
    }

    @GetMapping("/signaling/unprocessed")
    @Operation(
        summary = "Get unprocessed signaling messages",
        description = "Retrieve all unprocessed signaling messages for the current user"
    )
    public BaseResponse<List<SignalingMessageResponse>> getUnprocessedMessages() {
        log.info("Request to get unprocessed signaling messages");
        
        UUID userId = SecurityUtils.getCurrentUserId();
        List<SignalingMessageResponse> messages = webRTCService.getUnprocessedMessages(userId);
        
        return BaseResponse.ok(messages);
    }

    @PostMapping("/signaling/mark-processed")
    @Operation(
        summary = "Mark signaling messages as processed",
        description = "Mark specified signaling messages as processed"
    )
    public BaseResponse<Void> markMessagesAsProcessed(
            @Valid @RequestBody ProcessMessagesRequest request) {
        log.info("Request to mark {} messages as processed", request.getMessageIds().size());
        
        UUID userId = SecurityUtils.getCurrentUserId();
        webRTCService.markMessagesAsProcessed(userId, request.getMessageIds());
        
        return BaseResponse.ok();
    }

    @GetMapping("/calls/history")
    @Operation(
        summary = "Get call history",
        description = "Retrieve paginated call history for the current user"
    )
    public BaseResponse<Page<CallHistoryResponse>> getCallHistory(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("Request to get call history");
        
        UUID userId = SecurityUtils.getCurrentUserId();
        Page<CallHistoryResponse> history = webRTCService.getCallHistory(userId, pageable);
        
        return BaseResponse.ok(history);
    }

    @GetMapping("/calls/active")
    @Operation(
        summary = "Get active calls",
        description = "Retrieve all active calls for the current user"
    )
    public BaseResponse<List<CallResponse>> getActiveCalls() {
        log.info("Request to get active calls");
        
        UUID userId = SecurityUtils.getCurrentUserId();
        List<CallResponse> activeCalls = webRTCService.getActiveCalls(userId);
        
        return BaseResponse.ok(activeCalls);
    }

    @GetMapping("/calls/missed-count")
    @Operation(
        summary = "Get missed calls count",
        description = "Get the number of missed calls for the current user"
    )
    public BaseResponse<Long> getMissedCallsCount() {
        log.info("Request to get missed calls count");
        
        UUID userId = SecurityUtils.getCurrentUserId();
        Long missedCount = webRTCService.getMissedCallsCount(userId);
        
        return BaseResponse.ok(missedCount);
    }

    @GetMapping("/calls/{callSessionId}")
    @Operation(
        summary = "Get call session details",
        description = "Get details of a specific call session"
    )
    public BaseResponse<CallResponse> getCallSession(
            @Parameter(description = "Call session ID") @PathVariable UUID callSessionId) {
        log.info("Request to get call session: {}", callSessionId);
        
        // This would need to be implemented in the service
        // For now, just return a placeholder response
        return BaseResponse.ok();
    }

    @GetMapping("/health")
    @Operation(
        summary = "Health check",
        description = "Check if WebRTC service is healthy"
    )
    public BaseResponse<String> healthCheck() {
        log.info("WebRTC health check");
        return BaseResponse.ok("WebRTC service is healthy");
    }

    @PostMapping("/debug/trigger-notification/{userId}")
    public ResponseEntity<BaseResponse<String>> triggerDebugNotification(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "VOICE") String callType) {
        
        log.info("Triggering debug notification for user: {}", userId);
        
        try {
            // Create a fake call session for testing
            CallSession fakeCallSession = new CallSession();
            fakeCallSession.setId(UUID.randomUUID());
            fakeCallSession.setCallerId(UUID.randomUUID());
            fakeCallSession.setCalleeId(userId);
            fakeCallSession.setCallType(CallType.valueOf(callType));
            fakeCallSession.setStatus(CallStatus.RINGING);
            fakeCallSession.setStartTime(LocalDateTime.now());
            
            // Send WebSocket notification
            webSocketNotificationService.sendCallNotification(fakeCallSession);
            
            log.info("Debug notification sent to user: {} for call session: {}", userId, fakeCallSession.getId());
            
            return ResponseEntity.ok(BaseResponse.ok("Debug notification sent successfully to user: " + userId));
        } catch (Exception e) {
            log.error("Error sending debug notification", e);
            return ResponseEntity.badRequest()
                    .body(BaseResponse.badRequest(null, "Failed to send debug notification: " + e.getMessage()));
        }
    }

    @PostMapping("/debug/test-connection/{userId}")
    public ResponseEntity<BaseResponse<String>> testConnection(@PathVariable UUID userId) {
        log.info("Testing connection for user: {}", userId);
        
        try {
            webSocketNotificationService.sendConnectionStatus(userId, "TEST_CONNECTION");
            return ResponseEntity.ok(BaseResponse.ok("Test connection message sent to user: " + userId));
        } catch (Exception e) {
            log.error("Error testing connection", e);
            return ResponseEntity.badRequest()
                    .body(BaseResponse.badRequest(null, "Failed to test connection: " + e.getMessage()));
        }
    }
} 