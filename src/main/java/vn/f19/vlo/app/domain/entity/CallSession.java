package vn.f19.vlo.app.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import vn.f19.vlo.app.common.enums.CallStatus;
import vn.f19.vlo.app.common.enums.CallType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "call_session")
public class CallSession extends Audit {
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "caller_id", nullable = false)
    private UUID callerId;

    @Column(name = "callee_id", nullable = false)
    private UUID calleeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "call_type", nullable = false)
    private CallType callType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CallStatus status;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "duration")
    private Long duration; // in seconds

    @Column(name = "session_description", columnDefinition = "TEXT")
    private String sessionDescription;

    @OneToMany(mappedBy = "callSession", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CallParticipant> participants;

    @PrePersist
    protected void onCreate() {
        if (this.startTime == null) {
            this.startTime = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = CallStatus.INITIATED;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (this.status == CallStatus.ENDED && this.endTime == null) {
            this.endTime = LocalDateTime.now();
            if (this.startTime != null) {
                this.duration = java.time.Duration.between(this.startTime, this.endTime).getSeconds();
            }
        }
    }
} 