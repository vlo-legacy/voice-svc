package vn.f19.vlo.app.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.vlo.app.common.enums.CallStatus;
import vn.f19.vlo.app.common.enums.CallType;
import vn.f19.vlo.app.common.enums.SignalingType;
import vn.f19.vlo.app.domain.entity.CallParticipant;
import vn.f19.vlo.app.domain.entity.CallSession;
import vn.f19.vlo.app.domain.entity.SignalingMessage;
import vn.f19.vlo.app.dto.webrtc.*;
import vn.f19.vlo.app.repository.CallParticipantRepository;
import vn.f19.vlo.app.repository.CallSessionRepository;
import vn.f19.vlo.app.repository.SignalingMessageRepository;
import vn.f19.vlo.fw.web.rest.error.BadRequestException;
import vn.f19.vlo.fw.web.rest.error.NotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebRTCService {
    
    private final CallSessionRepository callSessionRepository;
    private final CallParticipantRepository callParticipantRepository;
    private final SignalingMessageRepository signalingMessageRepository;
    private final NotificationService notificationService;
    private final WebSocketNotificationService webSocketNotificationService;

    @Transactional
    public CallResponse initiateCall(UUID callerId, InitiateCallRequest request) {
        log.info("Initiating call from {} to {}", callerId, request.getCalleeId());
        
        // Check if caller is already in an active call
        List<CallSession> activeCalls = callSessionRepository.findActiveCallsByUserId(callerId, CallStatus.ACCEPTED);
        if (!activeCalls.isEmpty()) {
            throw new BadRequestException("User is already in an active call");
        }
        
        // Check if callee is already in an active call
        List<CallSession> calleeActiveCalls = callSessionRepository.findActiveCallsByUserId(request.getCalleeId(), CallStatus.ACCEPTED);
        if (!calleeActiveCalls.isEmpty()) {
            throw new BadRequestException("Callee is busy");
        }
        
        // Create new call session
        CallSession callSession = new CallSession();
        callSession.setCallerId(callerId);
        callSession.setCalleeId(request.getCalleeId());
        callSession.setCallType(request.getCallType());
        callSession.setStatus(CallStatus.INITIATED);
        callSession.setSessionDescription(request.getSessionDescription());
        callSession.setStartTime(LocalDateTime.now());
        
        callSession = callSessionRepository.save(callSession);
        
        // Create participants
        createCallParticipants(callSession, callerId, request.getCalleeId());
        
        // Send notification to callee
        notificationService.sendCallNotification(callSession);
        webSocketNotificationService.sendCallNotification(callSession);
        
        // Update status to ringing
        callSession.setStatus(CallStatus.RINGING);
        callSession = callSessionRepository.save(callSession);
        
        log.info("Call initiated successfully with session ID: {}", callSession.getId());
        return mapToCallResponse(callSession);
    }

    @Transactional
    public CallResponse handleCallAction(UUID userId, CallActionRequest request) {
        log.info("Handling call action {} for session {} by user {}", request.getAction(), request.getCallSessionId(), userId);
        
        CallSession callSession = callSessionRepository.findById(request.getCallSessionId())
                .orElseThrow(() -> new NotFoundException("Call session not found"));
        
        // Validate user can perform this action
        if (!callSession.getCallerId().equals(userId) && !callSession.getCalleeId().equals(userId)) {
            throw new BadRequestException("User not authorized to perform this action");
        }
        
        switch (request.getAction()) {
            case ACCEPTED:
                if (!callSession.getCalleeId().equals(userId)) {
                    throw new BadRequestException("Only callee can accept the call");
                }
                if (callSession.getStatus() != CallStatus.RINGING) {
                    throw new BadRequestException("Call is not in ringing state");
                }
                callSession.setStatus(CallStatus.ACCEPTED);
                callSession.setSessionDescription(request.getSessionDescription());
                break;
                
            case REJECTED:
                if (!callSession.getCalleeId().equals(userId)) {
                    throw new BadRequestException("Only callee can reject the call");
                }
                if (callSession.getStatus() != CallStatus.RINGING) {
                    throw new BadRequestException("Call is not in ringing state");
                }
                callSession.setStatus(CallStatus.REJECTED);
                callSession.setEndTime(LocalDateTime.now());
                break;
                
            case ENDED:
                if (callSession.getStatus() != CallStatus.ACCEPTED) {
                    throw new BadRequestException("Call is not in accepted state");
                }
                callSession.setStatus(CallStatus.ENDED);
                callSession.setEndTime(LocalDateTime.now());
                // Mark all participants as inactive
                List<CallParticipant> participants = callParticipantRepository.findByCallSessionIdAndIsActive(callSession.getId(), true);
                participants.forEach(participant -> {
                    participant.setIsActive(false);
                    participant.setLeftAt(LocalDateTime.now());
                });
                callParticipantRepository.saveAll(participants);
                break;
                
            default:
                throw new BadRequestException("Invalid call action");
        }
        
        callSession = callSessionRepository.save(callSession);
        
        // Send notification to other party
        UUID otherUserId = callSession.getCallerId().equals(userId) ? callSession.getCalleeId() : callSession.getCallerId();
        notificationService.sendCallActionNotification(callSession, otherUserId, request.getAction());
        webSocketNotificationService.sendCallStatusUpdate(callSession, otherUserId);
        
        log.info("Call action handled successfully for session: {}", callSession.getId());
        return mapToCallResponse(callSession);
    }

    @Transactional
    public SignalingMessageResponse sendSignalingMessage(UUID senderId, SignalingMessageRequest request) {
        log.info("Sending signaling message from {} to {} for session {}", senderId, request.getReceiverId(), request.getCallSessionId());
        
        // Validate call session exists
        CallSession callSession = callSessionRepository.findById(request.getCallSessionId())
                .orElseThrow(() -> new NotFoundException("Call session not found"));
        
        // Validate sender is part of the call
        if (!callSession.getCallerId().equals(senderId) && !callSession.getCalleeId().equals(senderId)) {
            throw new BadRequestException("User not authorized to send signaling message");
        }
        
        SignalingMessage message = new SignalingMessage();
        message.setCallSessionId(request.getCallSessionId());
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setType(request.getType());
        message.setPayload(request.getPayload());
        message.setTimestamp(LocalDateTime.now());
        message.setProcessed(false);
        
        message = signalingMessageRepository.save(message);
        
        // Send real-time notification to receiver
        notificationService.sendSignalingMessage(message);
        webSocketNotificationService.sendSignalingMessage(message);
        
        log.info("Signaling message sent successfully: {}", message.getId());
        return mapToSignalingMessageResponse(message);
    }

    @Transactional(readOnly = true)
    public List<SignalingMessageResponse> getUnprocessedMessages(UUID userId) {
        log.info("Getting unprocessed messages for user: {}", userId);
        
        List<SignalingMessage> messages = signalingMessageRepository.findUnprocessedMessagesByReceiver(userId);
        
        return messages.stream()
                .map(this::mapToSignalingMessageResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markMessagesAsProcessed(UUID userId, List<UUID> messageIds) {
        log.info("Marking messages as processed for user: {}", userId);
        
        List<SignalingMessage> messages = signalingMessageRepository.findAllById(messageIds);
        messages.forEach(message -> {
            if (message.getReceiverId().equals(userId)) {
                message.setProcessed(true);
            }
        });
        
        signalingMessageRepository.saveAll(messages);
    }

    @Transactional(readOnly = true)
    public Page<CallHistoryResponse> getCallHistory(UUID userId, Pageable pageable) {
        log.info("Getting call history for user: {}", userId);
        
        Page<CallSession> callSessions = callSessionRepository.findCallHistoryByUserId(userId, pageable);
        
        return callSessions.map(session -> {
            CallHistoryResponse response = new CallHistoryResponse();
            response.setCallSessionId(session.getId());
            response.setCallerId(session.getCallerId());
            response.setCalleeId(session.getCalleeId());
            response.setCallType(session.getCallType());
            response.setStatus(session.getStatus());
            response.setStartTime(session.getStartTime());
            response.setEndTime(session.getEndTime());
            response.setDuration(session.getDuration());
            response.setIsIncoming(session.getCalleeId().equals(userId));
            return response;
        });
    }

    @Transactional(readOnly = true)
    public List<CallResponse> getActiveCalls(UUID userId) {
        log.info("Getting active calls for user: {}", userId);
        
        List<CallSession> activeCalls = callSessionRepository.findActiveCallsByUserId(userId, CallStatus.ACCEPTED);
        
        return activeCalls.stream()
                .map(this::mapToCallResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Long getMissedCallsCount(UUID userId) {
        return callSessionRepository.countMissedCallsByUserId(userId, CallStatus.MISSED);
    }

    private void createCallParticipants(CallSession callSession, UUID callerId, UUID calleeId) {
        List<CallParticipant> participants = new ArrayList<>();
        
        // Create participant for caller
        CallParticipant callerParticipant = new CallParticipant();
        callerParticipant.setUserId(callerId);
        callerParticipant.setCallSession(callSession);
        callerParticipant.setIsActive(true);
        callerParticipant.setJoinedAt(LocalDateTime.now());
        participants.add(callerParticipant);
        
        // Create participant for callee
        CallParticipant calleeParticipant = new CallParticipant();
        calleeParticipant.setUserId(calleeId);
        calleeParticipant.setCallSession(callSession);
        calleeParticipant.setIsActive(true);
        calleeParticipant.setJoinedAt(LocalDateTime.now());
        participants.add(calleeParticipant);
        
        callParticipantRepository.saveAll(participants);
    }

    private CallResponse mapToCallResponse(CallSession callSession) {
        CallResponse response = new CallResponse();
        response.setCallSessionId(callSession.getId());
        response.setCallerId(callSession.getCallerId());
        response.setCalleeId(callSession.getCalleeId());
        response.setCallType(callSession.getCallType());
        response.setStatus(callSession.getStatus());
        response.setStartTime(callSession.getStartTime());
        response.setEndTime(callSession.getEndTime());
        response.setDuration(callSession.getDuration());
        response.setSessionDescription(callSession.getSessionDescription());
        return response;
    }

    private SignalingMessageResponse mapToSignalingMessageResponse(SignalingMessage message) {
        SignalingMessageResponse response = new SignalingMessageResponse();
        response.setId(message.getId());
        response.setCallSessionId(message.getCallSessionId());
        response.setSenderId(message.getSenderId());
        response.setReceiverId(message.getReceiverId());
        response.setType(message.getType());
        response.setPayload(message.getPayload());
        response.setTimestamp(message.getTimestamp());
        response.setProcessed(message.getProcessed());
        return response;
    }
} 