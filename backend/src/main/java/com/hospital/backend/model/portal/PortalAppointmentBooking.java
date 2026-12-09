package com.hospital.backend.model.portal;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "portal_appointment_bookings")
@CompoundIndex(name = "uniq_active_slot", def = "{'slotId': 1, 'status': 1}", unique = true)
public class PortalAppointmentBooking {
    @Id
    private String id;
    private String patientId;
    private String facilityId;
    private String slotId;
    @Indexed(unique = true)
    private String idempotencyKey;
    @Builder.Default
    private String status = "BOOKED";
    @Version
    private Long version;
    private Instant createdAt;
}
