package com.hospital.backend.dto.or;

import com.hospital.backend.enums.OperatingRoomStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class CreateOperatingRoomRequest {
    @NotBlank
    private String siteId;
    @NotBlank
    private String roomCode;
    @NotBlank
    private String name;
    private String department;
    private List<String> capabilities;
    private List<String> equipmentCategories;
    @NotNull
    private OperatingRoomStatus status;
    @Min(0)
    private Integer turnoverMinutesPolicy;
    private Instant effectiveFrom;
    private Instant effectiveTo;
}
