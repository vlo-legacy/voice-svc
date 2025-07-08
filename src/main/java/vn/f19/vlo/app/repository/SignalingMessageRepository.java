package vn.f19.vlo.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.vlo.app.common.enums.SignalingType;
import vn.f19.vlo.app.domain.entity.SignalingMessage;

import java.util.List;
import java.util.UUID;

@Repository
public interface SignalingMessageRepository extends JpaRepository<SignalingMessage, UUID> {
    
    List<SignalingMessage> findByCallSessionIdOrderByTimestampAsc(UUID callSessionId);
    
    List<SignalingMessage> findByReceiverIdAndProcessed(UUID receiverId, Boolean processed);
    
    List<SignalingMessage> findByCallSessionIdAndType(UUID callSessionId, SignalingType type);
    
    @Query("SELECT sm FROM SignalingMessage sm WHERE sm.callSessionId = :callSessionId AND sm.receiverId = :receiverId AND sm.processed = false ORDER BY sm.timestamp ASC")
    List<SignalingMessage> findUnprocessedMessagesByCallSessionAndReceiver(@Param("callSessionId") UUID callSessionId, @Param("receiverId") UUID receiverId);
    
    @Query("SELECT sm FROM SignalingMessage sm WHERE sm.receiverId = :receiverId AND sm.processed = false ORDER BY sm.timestamp ASC")
    List<SignalingMessage> findUnprocessedMessagesByReceiver(@Param("receiverId") UUID receiverId);
    
    Long countByCallSessionIdAndProcessed(UUID callSessionId, Boolean processed);
} 