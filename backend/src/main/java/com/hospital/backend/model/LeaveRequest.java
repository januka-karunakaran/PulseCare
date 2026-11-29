package com.hospital.backend.model;

import com.hospital.backend.enums.LeaveStatus;
import com.hospital.backend.enums.LeaveType;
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
import java.time.LocalDate;

@Document(collection = "staff_leave_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "leave_user_dates_idx", def = "{'userId': 1, 'startDate': 1, 'endDate': 1, 'status': 1}"),
        @CompoundIndex(name = "leave_dept_status_idx", def = "{'department': 1, 'status': 1}")
})
public class LeaveRequest {

    @Id
    private String id;

    private String userId;

    private String employeeCode;

    private String staffName;

    private String department;

    private LeaveType leaveType;

    private LocalDate startDate;

    private LocalDate endDate;

    private String reason;

    @Builder.Default
    private LeaveStatus status = LeaveStatus.REQUESTED;

    private String approvedByUserId;

    private String approvedByName;

    private Instant approvedAt;

    private String rejectionReason;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
