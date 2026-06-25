package com.session20_bai3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class OrderSummaryDTO {

    @JsonProperty("total_spent")
    private double totalSpent;

    @JsonProperty("purchased_items")
    private List<String> purchasedItems;

    public OrderSummaryDTO(double totalSpent, List<String> purchasedItems) {
        this.totalSpent = totalSpent;
        this.purchasedItems = purchasedItems;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public List<String> getPurchasedItems() {
        return purchasedItems;
    }

    public void setPurchasedItems(List<String> purchasedItems) {
        this.purchasedItems = purchasedItems;
    }
}
