package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.enums.PaymentStatus;
import lombok.Data;
import java.util.UUID;
import com.example.e_blok.models.dto.auth.PublicUserDTO;

@Data
public class MonthlyObligationDTO {
    private UUID id;
    private UUID apartmentId;
    private ApartmentDTO apartment;
    private PublicUserDTO paidBy;
    private FeeTemplateDTO feeTemplate;
    private Integer month;
    private Integer year;
    private Double totalAmount;
    private PaymentStatus status;
}
