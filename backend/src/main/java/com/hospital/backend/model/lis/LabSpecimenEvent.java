package com.hospital.backend.model.lis;

import com.hospital.backend.enums.SpecimenStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_specimen_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_spec_event_idx", def = "{'specimenId': 1, 'occurredAt': -1}")
})
public class LabSpecimenEvent {

    @Id
    private String id;

    private String specimenId;

    private String labOrderId;

    private String patientId;

    private SpecimenStatus fromStatus;

    private SpecimenStatus toStatus;

    private String notes;

    private String actorUserId;

    private Instant occurredAt;
}
