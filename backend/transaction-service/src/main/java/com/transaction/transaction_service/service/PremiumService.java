package com.transaction.transaction_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.transaction.transaction_service.dtos.requests.PremiumRequestDTO;
import com.transaction.transaction_service.dtos.responses.PremiumResponseDTO;
import com.transaction.transaction_service.exceptions.TransactionException;
import com.transaction.transaction_service.models.benefit.Premium;
import com.transaction.transaction_service.repositories.PremiumRepository;

import lombok.*;

@Service
@RequiredArgsConstructor
public class PremiumService {
    
    private final PremiumRepository premiumRepository;
    
    public PremiumResponseDTO createNewPremium(PremiumRequestDTO rq) {
        if (rq.getName() == null || rq.getName().isEmpty()) {
            throw new TransactionException("Name is required");
        }
        Premium premium = Premium.builder()
            .name(rq.getName())
            .description(rq.getDescription())
            .price(rq.getPrice())
            .type(rq.getType())
            .isActive(rq.isActive())
            .build();

        Premium savedPremium = premiumRepository.save(premium);
        return new PremiumResponseDTO(savedPremium.getName(), savedPremium.getDescription(), savedPremium.getPrice(), savedPremium.getType(), savedPremium.isActive());
    }

    public List<Premium> getAllPremiums() {
        return premiumRepository.findAll();
    }

    public void deletePremium(String id) {
        if (!premiumRepository.existsById(id)) {
            throw new RuntimeException("Premium with id " + id + " not found");
        }
        premiumRepository.deleteById(id);
    }

}
