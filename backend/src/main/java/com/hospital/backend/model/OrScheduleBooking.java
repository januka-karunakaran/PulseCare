package com.hospital.backend.model;

import com.hospital.backend.enums.OrBookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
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
@Document(collection = "or_schedule_bookings")
@CompoundIndex(name = "idx_or_booking_room_window", def = "{'siteId': 1, 'roomId': 1, 'status': 1, 'startAt': 1, 'effectiveEndAt': 1}")
public class OrScheduleBooking {
    @Id
    private String id;

    private String siteId;
    private String roomId;
    private String caseId;

    @Indexed(unique = true, sparse = true)
    private String idempotencyKey;

    private Instant startAt;
    private Instant endAt;
    private int turnoverMinutes;
    private Instant effectiveEndAt;

    private OrBookingStatus status;
    private String rescheduledFromBookingId;
    private String cancellationReason;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt;

    private String updatedBy;
}
