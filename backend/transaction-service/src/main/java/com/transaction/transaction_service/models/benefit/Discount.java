package com.transaction.transaction_service.models.benefit;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// This model manages discount codes or promotiions applied to transactions
// Discount codes will reduce the total value of the transaction

@Document(collection = "discounts")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Discount {
    @Id
    private String id;
    private String code; // The discount code
    private Integer amount; // The amount of discount
    private String status; // The status of the discount (active, inactive)
    private LocalDateTime createAt; // Time of discount created
    private LocalDateTime expirationDate; // The expiration date of the discount
}
