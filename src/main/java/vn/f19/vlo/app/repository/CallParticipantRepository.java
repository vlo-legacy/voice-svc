package vn.f19.vlo.app.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import vn.f19.vlo.app.domain.entity.CallParticipant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CallParticipantRepository extends JpaRepository<CallParticipant, UUID> {
    
    List<CallParticipant> findByCallSessionIdAndIsActive(UUID callSessionId, Boolean isActive);
    
    Optional<CallParticipant> findByCallSessionIdAndUserId(UUID callSessionId, UUID userId);
    
    @Query("SELECT cp FROM CallParticipant cp WHERE cp.callSession.id = :callSessionId AND cp.isActive = true")
    List<CallParticipant> findActiveParticipantsByCallSessionId(@Param("callSessionId") UUID callSessionId);
    
    @Query("SELECT cp FROM CallParticipant cp WHERE cp.userId = :userId AND cp.isActive = true")
    List<CallParticipant> findActiveCallsByUserId(@Param("userId") UUID userId);
    
    Long countByCallSessionIdAndIsActive(UUID callSessionId, Boolean isActive);
} 