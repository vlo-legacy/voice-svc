package vn.f19.vlo.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import vn.f19.vlo.app.common.enums.CallStatus;
import vn.f19.vlo.app.domain.entity.CallSession;
import vn.f19.vlo.app.domain.entity.SignalingMessage;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    public void sendCallNotification(CallSession callSession) {
        log.info("Sending call notification for session: {}", callSession.getId());
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "CALL_INVITATION");
        notification.put("callSessionId", callSession.getId());
        notification.put("callerId", callSession.getCallerId());
        notification.put("calleeId", callSession.getCalleeId());
        notification.put("callType", callSession.getCallType());
        notification.put("status", callSession.getStatus());
        notification.put("timestamp", callSession.getStartTime());
        
        try {
            String notificationJson = objectMapper.writeValueAsString(notification);
            kafkaTemplate.send("voice-call-notifications", callSession.getCalleeId().toString(), notificationJson);
            log.info("Call notification sent to user: {}", callSession.getCalleeId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize call notification: {}", e.getMessage());
        }
    }
    
    public void sendCallActionNotification(CallSession callSession, Object otherUserId, CallStatus action) {
        log.info("Sending call action notification for session: {} with action: {}", callSession.getId(), action);
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "CALL_ACTION");
        notification.put("callSessionId", callSession.getId());
        notification.put("action", action);
        notification.put("callerId", callSession.getCallerId());
        notification.put("calleeId", callSession.getCalleeId());
        notification.put("timestamp", callSession.getEndTime() != null ? callSession.getEndTime() : callSession.getStartTime());
        
        try {
            String notificationJson = objectMapper.writeValueAsString(notification);
            kafkaTemplate.send("voice-call-notifications", otherUserId.toString(), notificationJson);
            log.info("Call action notification sent to user: {}", otherUserId);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize call action notification: {}", e.getMessage());
        }
    }
    
    public void sendSignalingMessage(SignalingMessage message) {
        log.info("Sending signaling message: {}", message.getId());
        
        Map<String, Object> notification = new HashMap<>();
        notification.put("type", "SIGNALING_MESSAGE");
        notification.put("messageId", message.getId());
        notification.put("callSessionId", message.getCallSessionId());
        notification.put("senderId", message.getSenderId());
        notification.put("signalingType", message.getType());
        notification.put("payload", message.getPayload());
        notification.put("timestamp", message.getTimestamp());
        
        try {
            String notificationJson = objectMapper.writeValueAsString(notification);
            kafkaTemplate.send("voice-call-signaling", message.getReceiverId().toString(), notificationJson);
            log.info("Signaling message sent to user: {}", message.getReceiverId());
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize signaling message: {}", e.getMessage());
        }
    }
} 