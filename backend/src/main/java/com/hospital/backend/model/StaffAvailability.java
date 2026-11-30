package com.hospital.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "staff_availabilities")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "staff_avail_user_uidx", def = "{'userId': 1}", unique = true)
})
public class StaffAvailability {

    @Id
    private String id;

    private String userId;

    @Builder.Default
    private String timezone = "Asia/Colombo";

    @Builder.Default
    private List<AvailabilitySlot> recurringSlots = new ArrayList<>();

    @Builder.Default
    private List<LocalDate> blackoutDates = new ArrayList<>();

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AvailabilitySlot {
        private DayOfWeek dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private Boolean available;
    }
}
