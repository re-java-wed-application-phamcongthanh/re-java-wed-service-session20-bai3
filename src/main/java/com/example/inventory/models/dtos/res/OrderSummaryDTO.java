package com.example.inventory.models.dtos.res;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderSummaryDTO {
    @JsonProperty("total_spent")
    private double totalSpent;

    @JsonProperty("purchased_items")
    private List<String> purchasedItems;
}
