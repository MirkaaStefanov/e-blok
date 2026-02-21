package com.example.e_blok.models.dto.condominium;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TransactionDTO {
    private UUID id;
    private UUID apartmentId;
    private Double amountPaid;
    private LocalDateTime paymentDate;
    private String description;
}
