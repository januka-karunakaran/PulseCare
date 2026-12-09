package com.hospital.backend.model.finance;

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
@Document(collection = "finance_chart_of_accounts")
public class FinanceAccount {
    @Id
    private String id;
    @Indexed(unique = true)
    private String accountCode;
    private String name;
    private String accountType;
    private String parentAccountCode;
    @Builder.Default
    private boolean postingAllowed = true;
    @Builder.Default
    private boolean active = true;
}
