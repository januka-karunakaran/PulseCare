package com.hospital.backend.model;

import com.hospital.backend.enums.ShiftSwapStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "shift_swap_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "swap_requestor_target_idx", def = "{'requestorUserId': 1, 'targetUserId': 1, 'status': 1}"),
        @CompoundIndex(name = "swap_period_idx", def = "{'rosterPeriodId': 1, 'status': 1}")
})
public class ShiftSwapRequest {

    @Id
    private String id;

    private String rosterPeriodId;

    private String requestorShiftId;

    private String requestorUserId;

    private String requestorName;

    private String targetShiftId;

    private String targetUserId;

    private String targetName;

    private String reason;

    @Builder.Default
    private ShiftSwapStatus status = ShiftSwapStatus.REQUESTED;

    private Instant peerRespondedAt;

    private String managerUserId;

    private String managerName;

    private Instant managerApprovedAt;

    private String rejectionReason;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
