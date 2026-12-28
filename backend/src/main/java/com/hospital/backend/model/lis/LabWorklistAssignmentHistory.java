package com.hospital.backend.model.lis;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_worklist_assignments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_wl_assign_item_idx", def = "{'worklistItemId': 1, 'assignedAt': -1}")
})
public class LabWorklistAssignmentHistory {

    @Id
    private String id;

    private String worklistItemId;

    private String previousAssigneeUserId;

    private String newAssigneeUserId;

    private String assignedByUserId;

    private String reason;

    private Instant assignedAt;
}
