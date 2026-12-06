package com.hospital.backend.model;

import com.hospital.backend.enums.EquipmentReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "or_equipment_reservations")
@CompoundIndex(name = "idx_equip_res_window", def = "{'equipmentSetId': 1, 'status': 1, 'startAt': 1, 'endAt': 1}")
public class EquipmentReservation {
    @Id
    private String id;
    private String equipmentSetId;
    private String caseId;
    private Instant startAt;
    private Instant endAt;
    private EquipmentReservationStatus status;

    @Version
    private Long version;
    private String updatedBy;
}
