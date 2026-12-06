package com.hospital.backend.model;

import com.hospital.backend.enums.OperatingRoomStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "operating_rooms")
@CompoundIndex(name = "idx_or_site_code_unique", def = "{'siteId': 1, 'roomCode': 1}", unique = true)
public class OperatingRoom {
    @Id
    private String id;

    private String siteId;
    private String roomCode;
    private String name;
    private String department;
    private List<String> capabilities;
    private List<String> equipmentCategories;
    private OperatingRoomStatus status;
    private Integer turnoverMinutesPolicy;
    private Instant effectiveFrom;
    private Instant effectiveTo;

    @Version
    private Long version;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    private String updatedBy;
}
