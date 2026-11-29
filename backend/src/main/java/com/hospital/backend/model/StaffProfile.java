package com.hospital.backend.model;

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
import java.util.ArrayList;
import java.util.List;

@Document(collection = "staff_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "staff_user_uidx", def = "{'userId': 1}", unique = true),
        @CompoundIndex(name = "staff_dept_role_idx", def = "{'department': 1, 'role': 1, 'active': 1}")
})
public class StaffProfile {

    @Id
    private String id;

    private String userId;

    private String employeeCode;

    private String fullName;

    private String email;

    private String phone;

    private StaffRole role;

    private String department;

    @Builder.Default
    private Double contractualHoursPerWeek = 40.0;

    @Builder.Default
    private List<String> primarySkills = new ArrayList<>();

    @Builder.Default
    private List<String> certifications = new ArrayList<>();

    @Builder.Default
    private Boolean active = true;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
