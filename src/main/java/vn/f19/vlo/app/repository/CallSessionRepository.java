package vn.f19.vlo.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.vlo.app.common.enums.CallStatus;
import vn.f19.vlo.app.domain.entity.CallSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CallSessionRepository extends JpaRepository<CallSession, UUID> {
    
    Optional<CallSession> findByIdAndStatus(UUID id, CallStatus status);
    
    List<CallSession> findByCallerIdAndStatus(UUID callerId, CallStatus status);
    
    List<CallSession> findByCalleeIdAndStatus(UUID calleeId, CallStatus status);
    
    @Query("SELECT cs FROM CallSession cs WHERE (cs.callerId = :userId OR cs.calleeId = :userId) AND cs.status = :status")
    List<CallSession> findActiveCallsByUserId(@Param("userId") UUID userId, @Param("status") CallStatus status);
    
    @Query("SELECT cs FROM CallSession cs WHERE cs.callerId = :userId OR cs.calleeId = :userId ORDER BY cs.startTime DESC")
    Page<CallSession> findCallHistoryByUserId(@Param("userId") UUID userId, Pageable pageable);
    
    @Query("SELECT cs FROM CallSession cs WHERE (cs.callerId = :userId OR cs.calleeId = :userId) AND cs.status IN :statuses ORDER BY cs.startTime DESC")
    List<CallSession> findCallsByUserIdAndStatuses(@Param("userId") UUID userId, @Param("statuses") List<CallStatus> statuses);
    
    @Query("SELECT COUNT(cs) FROM CallSession cs WHERE cs.calleeId = :userId AND cs.status = :status")
    Long countMissedCallsByUserId(@Param("userId") UUID userId, @Param("status") CallStatus status);
} 