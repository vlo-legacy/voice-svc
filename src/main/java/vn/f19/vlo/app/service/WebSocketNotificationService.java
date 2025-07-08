package vn.f19.vlo.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import vn.f19.vlo.app.domain.entity.CallSession;
import vn.f19.vlo.app.domain.entity.SignalingMessage;
import vn.f19.vlo.app.dto.webrtc.CallResponse;
import vn.f19.vlo.app.dto.webrtc.SignalingMessageResponse;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;

    public void sendCallNotification(CallSession callSession) {
        log.info("Sending WebSocket call notification for session: {} to callee: {}", 
                callSession.getId(), callSession.getCalleeId());
        
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "CALL_INVITATION");
            notification.put("callSessionId", callSession.getId());
            notification.put("callerId", callSession.getCallerId());
            notification.put("callType", callSession.getCallType());
            notification.put("status", callSession.getStatus());
            notification.put("timestamp", callSession.getStartTime());
            
            // Include session description (SDP offer) for WebRTC
            if (callSession.getSessionDescription() != null && !callSession.getSessionDescription().isEmpty()) {
                notification.put("sessionDescription", callSession.getSessionDescription());
                log.debug("Including SDP offer in call notification");
            }
            
            String destination = "/queue/call-notifications";
            String userId = callSession.getCalleeId().toString();
            
            log.info("Sending notification to userId: {} at destination: {}", userId, destination);
            log.debug("Notification payload: {}", notification);
            
            messagingTemplate.convertAndSendToUser(userId, destination, notification);
            
            log.info("WebSocket call notification sent successfully to user: {}", callSession.getCalleeId());
        } catch (Exception e) {
            log.error("Failed to send WebSocket call notification for session: {} to user: {}. Error: {}", 
                    callSession.getId(), callSession.getCalleeId(), e.getMessage(), e);
        }
    }
    
    public void sendCallStatusUpdate(CallSession callSession, UUID userId) {
        log.info("Sending WebSocket call status update for session: {} to user: {}", 
                callSession.getId(), userId);
        
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "CALL_STATUS_UPDATE");
            notification.put("callSessionId", callSession.getId());
            notification.put("status", callSession.getStatus());
            notification.put("callerId", callSession.getCallerId());
            notification.put("calleeId", callSession.getCalleeId());
            notification.put("timestamp", callSession.getEndTime() != null ? callSession.getEndTime() : callSession.getStartTime());
            
            String destination = "/queue/call-notifications";
            
            log.info("Sending status update to userId: {} at destination: {}", userId, destination);
            log.debug("Status update payload: {}", notification);
            
            messagingTemplate.convertAndSendToUser(userId.toString(), destination, notification);
            
            log.info("WebSocket call status update sent successfully to user: {}", userId);
        } catch (Exception e) {
            log.error("Failed to send WebSocket call status update for session: {} to user: {}. Error: {}", 
                    callSession.getId(), userId, e.getMessage(), e);
        }
    }
    
    public void sendSignalingMessage(SignalingMessage message) {
        log.info("Sending WebSocket signaling message: {} to receiver: {}", 
                message.getId(), message.getReceiverId());
        
        try {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "SIGNALING_MESSAGE");
            notification.put("id", message.getId());
            notification.put("callSessionId", message.getCallSessionId());
            notification.put("senderId", message.getSenderId());
            notification.put("signalingType", message.getType());
            notification.put("payload", message.getPayload());
            notification.put("timestamp", message.getTimestamp());
            
            String destination = "/queue/signaling";
            String userId = message.getReceiverId().toString();
            
            log.info("Sending signaling message to userId: {} at destination: {}", userId, destination);
            log.debug("Signaling message payload: {}", notification);
            
            messagingTemplate.convertAndSendToUser(userId, destination, notification);
            
            log.info("WebSocket signaling message sent successfully to user: {}", message.getReceiverId());
        } catch (Exception e) {
            log.error("Failed to send WebSocket signaling message: {} to user: {}. Error: {}", 
                    message.getId(), message.getReceiverId(), e.getMessage(), e);
        }
    }
    
    public void sendConnectionStatus(UUID userId, String status) {
        log.info("Sending WebSocket connection status to user: {}", userId);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "CONNECTION_STATUS");
        notification.put("status", status);
        notification.put("timestamp", System.currentTimeMillis());
        
        messagingTemplate.convertAndSendToUser(
            userId.toString(),
            "/queue/connection-status",
            notification
        );
    }
} 