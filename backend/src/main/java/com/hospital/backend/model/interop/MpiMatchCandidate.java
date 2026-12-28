package com.hospital.backend.model.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "interop_mpi_candidates")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "interop_mpi_cand_status_idx", def = "{'status': 1, 'createdAt': -1}")
})
public class MpiMatchCandidate {

    @Id
    private String id;

    private String candidatePatientId;

    private String secondaryPatientId;

    private String externalSystem;

    private String externalIdentifier;

    private double matchScore;

    @Builder.Default
    private List<String> matchingEvidence = new ArrayList<>();

    @Builder.Default
    private boolean autoMergeAllowed = false;

    private MpiMatchStatus status;

    private String reviewedByUserId;

    private String reviewNotes;

    private Instant createdAt;

    private Instant reviewedAt;
}
