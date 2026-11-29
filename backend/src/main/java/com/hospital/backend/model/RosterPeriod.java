package com.hospital.backend.model;

import com.hospital.backend.enums.RosterPeriodStatus;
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

@Document(collection = "roster_periods")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "roster_period_dept_dates_idx", def = "{'department': 1, 'startDate': 1, 'endDate': 1}", unique = true)
})
public class RosterPeriod {

    @Id
    private String id;

    private String name;

    private String department;

    private LocalDate startDate;

    private LocalDate endDate;

    @Builder.Default
    private RosterPeriodStatus status = RosterPeriodStatus.DRAFT;

    private String publishedByUserId;

    private Instant publishedAt;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;
}
