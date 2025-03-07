package com.transaction.transaction_service.dtos.responses;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PremiumResponseDTO {
    private String name;              // Name of the benefit ("Monthly Subscription", "Exclusive Content")
    private String description;       // Description of the benefit
    private double price;             // Price for the premium benefit
    private String type;              // Type of premium benefit (e.g., "subscription", "one-time", "exclusive_content")
    private boolean isActive; 
}
