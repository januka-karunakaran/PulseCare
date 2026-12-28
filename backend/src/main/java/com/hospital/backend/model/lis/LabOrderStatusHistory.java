package com.hospital.backend.model.lis;

import com.hospital.backend.enums.LabOrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "lis_order_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndexes({
        @CompoundIndex(name = "lis_order_hist_idx", def = "{'labOrderId': 1, 'changedAt': -1}")
})
public class LabOrderStatusHistory {

    @Id
    private String id;

    private String labOrderId;

    private LabOrderStatus fromStatus;

    private LabOrderStatus toStatus;

    private String reason;

    private String changedByUserId;

    private Instant changedAt;
}
