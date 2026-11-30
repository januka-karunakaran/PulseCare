package com.hospital.backend.model;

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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "shift_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "shift_tpl_dept_code_idx", def = "{'department': 1, 'templateCode': 1}", unique = true)
})
public class ShiftTemplate {

    @Id
    private String id;

    private String templateCode;

    private String name;

    private String department;

    private ShiftType shiftType;

    private LocalTime startTime;

    private LocalTime endTime;

    @Builder.Default
    private Double durationHours = 8.0;

    @Builder.Default
    private StaffRole requiredRole = StaffRole.NURSE;

    @Builder.Default
    private Integer minimumStaffCount = 1;

    @Builder.Default
    private List<String> requiredSkills = new ArrayList<>();

    @Builder.Default
    private Boolean active = true;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
