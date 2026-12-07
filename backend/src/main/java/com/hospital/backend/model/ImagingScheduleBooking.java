package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "imaging_schedule_bookings")
@CompoundIndex(name = "idx_rad_sched_modality_window", def = "{'siteId': 1, 'modalityId': 1, 'status': 1, 'startAt': 1, 'endAt': 1}")
public class ImagingScheduleBooking {
    @Id
    private String id;
    private String siteId;
    private String modalityId;
    private String orderId;
    private Instant startAt;
    private Instant endAt;
    private String status; // CONFIRMED, CANCELLED
    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;
    @Version
    private Long version;
    private String updatedBy;
}
