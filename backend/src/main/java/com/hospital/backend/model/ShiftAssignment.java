package com.hospital.backend.model;

import com.hospital.backend.enums.ShiftAssignmentStatus;
import com.hospital.backend.enums.ShiftType;
import com.hospital.backend.enums.StaffRole;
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

@Document(collection = "shift_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "shift_assign_user_time_idx", def = "{'userId': 1, 'startDateTime': 1, 'endDateTime': 1}"),
        @CompoundIndex(name = "shift_assign_period_dept_idx", def = "{'rosterPeriodId': 1, 'department': 1, 'date': 1}")
})
public class ShiftAssignment {

    @Id
    private String id;

    private String rosterPeriodId;

    private String shiftTemplateId;

    private String templateCode;

    private String userId;

    private String employeeCode;

    private String staffName;

    private StaffRole role;

    private String department;

    private LocalDate date;

    private ShiftType shiftType;

    // Stored in UTC
    private Instant startDateTime;

    private Instant endDateTime;

    private Double durationHours;

    @Builder.Default
    private ShiftAssignmentStatus status = ShiftAssignmentStatus.SCHEDULED;

    private String notes;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
