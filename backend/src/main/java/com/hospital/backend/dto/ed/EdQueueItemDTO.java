package com.hospital.backend.dto.ed;

import com.hospital.backend.enums.EdVisitStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EdQueueItemDTO {
    private String visitNumber;
    private String siteId;
    private EdVisitStatus status;
    private Instant createdAt;
}
