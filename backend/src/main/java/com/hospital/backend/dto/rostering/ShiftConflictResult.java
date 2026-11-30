package com.hospital.backend.dto.rostering;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShiftConflictResult {
    @Builder.Default
    private boolean hasConflict = false;

    @Builder.Default
    private List<String> conflictReasons = new ArrayList<>();

    public void addConflict(String reason) {
        this.hasConflict = true;
        if (this.conflictReasons == null) {
            this.conflictReasons = new ArrayList<>();
        }
        this.conflictReasons.add(reason);
    }
}
