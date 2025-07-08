package vn.f19.vlo.app.controller.v1;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import vn.f19.vlo.app.dto.webrtc.SignalingMessageRequest;
import vn.f19.vlo.app.dto.webrtc.SignalingMessageResponse;
import vn.f19.vlo.app.service.WebRTCService;

import java.util.UUID;

@Slf4j
@Controller
@RequiredArgsConstructor
public class WebRTCWebSocketController {
    
    private final WebRTCService webRTCService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/webrtc/signaling")
    public void handleSignalingMessage(
            @Payload SignalingMessageRequest request,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("Received WebSocket signaling message: {}", request.getType());
        
        try {
            // Get sender ID from session attributes
            String userIdStr = (String) headerAccessor.getSessionAttributes().get("userId");
            UUID senderId = UUID.fromString(userIdStr);
            
            // Send through service
            SignalingMessageResponse response = webRTCService.sendSignalingMessage(senderId, request);
            
            // Send to specific user
            messagingTemplate.convertAndSendToUser(
                request.getReceiverId().toString(),
                "/queue/signaling",
                response
            );
            
        } catch (Exception e) {
            log.error("Error handling signaling message: {}", e.getMessage());
            // Send error back to sender
            messagingTemplate.convertAndSendToUser(
                headerAccessor.getSessionAttributes().get("userId").toString(),
                "/queue/errors",
                "Error processing signaling message: " + e.getMessage()
            );
        }
    }

    @MessageMapping("/webrtc/join")
    public void handleJoinCall(
            @Payload String callSessionId,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("User joining call session: {}", callSessionId);
        
        try {
            String userIdStr = (String) headerAccessor.getSessionAttributes().get("userId");
            UUID userId = UUID.fromString(userIdStr);
            
            // Subscribe user to call session topic
            messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/call-events",
                "Joined call session: " + callSessionId
            );
            
        } catch (Exception e) {
            log.error("Error handling join call: {}", e.getMessage());
        }
    }

    @MessageMapping("/webrtc/leave")
    public void handleLeaveCall(
            @Payload String callSessionId,
            SimpMessageHeaderAccessor headerAccessor) {
        
        log.info("User leaving call session: {}", callSessionId);
        
        try {
            String userIdStr = (String) headerAccessor.getSessionAttributes().get("userId");
            UUID userId = UUID.fromString(userIdStr);
            
            // Notify user of leaving
            messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/call-events",
                "Left call session: " + callSessionId
            );
            
        } catch (Exception e) {
            log.error("Error handling leave call: {}", e.getMessage());
        }
    }
} 