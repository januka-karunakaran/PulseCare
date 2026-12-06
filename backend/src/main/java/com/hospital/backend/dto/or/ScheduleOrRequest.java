package com.hospital.backend.dto.or;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class ScheduleOrRequest {
    @NotBlank
    private String siteId;
    @NotBlank
    private String roomId;
    @NotBlank
    private String caseId;
    @NotNull
    private Instant startAt;
    @NotNull
    private Instant endAt;
    @Min(0)
    private int turnoverMinutes;
    private String idempotencyKey;
}
