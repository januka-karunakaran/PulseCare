package com.hospital.backend.model.biomedical;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "biomedical_equipment")
public class BiomedicalEquipment {
    @Id
    private String id;
    @Indexed(unique = true)
    private String assetTag;
    private String facilityId;
    private String category;
    @Builder.Default
    private String lifecycleStatus = "REGISTERED";
}
