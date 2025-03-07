package com.transaction.transaction_service.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.transaction_service.dtos.requests.PremiumRequestDTO;
import com.transaction.transaction_service.dtos.responses.PremiumResponseDTO;
import com.transaction.transaction_service.models.benefit.Premium;
import com.transaction.transaction_service.responses.ApiResponse;
import com.transaction.transaction_service.service.PremiumService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/premium")
@RequiredArgsConstructor
public class PremiumController {
    
    private final PremiumService premiumService;

    @PostMapping
    public ApiResponse<PremiumResponseDTO> createNewPremium(@RequestBody PremiumRequestDTO request) {
        PremiumResponseDTO response = premiumService.createNewPremium(request);
        return new ApiResponse<>(true, "Premium created successfully", response);
    }

    // Use this for fetching all premiums
    @GetMapping
    public ApiResponse<List<Premium>> getAllPremiums() {
        List<Premium> premiums = premiumService.getAllPremiums();
        return new ApiResponse<>(true, "Premiums retrieved successfully", premiums);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deletePremium(@PathVariable String id) {
        premiumService.deletePremium(id);
        return new ApiResponse<>(true, "Premium deleted", "Premium " + id + " has been deleted.");
    }
}
