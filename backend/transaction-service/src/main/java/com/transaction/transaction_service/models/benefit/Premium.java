package com.transaction.transaction_service.models.benefit;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.*;

@Document(collection = "premium_benefits")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Premium {
    @Id
    private String id;                // Premium benefit ID
    private String name;              // Name of the benefit ("Monthly Subscription", "Exclusive Content")
    private String description;       // Description of the benefit
    private double price;             // Price for the premium benefit
    private String type;              // Type of premium benefit (e.g., "subscription", "one-time", "exclusive_content")
    private boolean isActive;         // Whether the premium benefit is currently available for purchase
    private LocalDateTime createdAt; 
    private LocalDateTime updatedAt;  
}

