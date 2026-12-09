package com.hospital.backend.model.support;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "support_linen_batches")
public class LinenBatch {
    @Id
    private String id;
    private String facilityId;
    private boolean contaminated;
    @Builder.Default
    private String status = "COLLECTED";
}
