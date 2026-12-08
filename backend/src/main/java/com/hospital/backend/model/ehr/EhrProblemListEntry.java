package com.hospital.backend.model.ehr;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "ehr_problem_list")
public class EhrProblemListEntry {
    @Id
    private String id;

    @Indexed
    private String patientId;

    private String code;
    private String codeSystem;
    private String description;
    private String documentedBy;
    private String status = "ACTIVE";
}
