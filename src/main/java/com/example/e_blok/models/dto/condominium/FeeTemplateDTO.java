package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.enums.CalculationMethod;
import lombok.Data;
import java.util.UUID;

@Data
public class FeeTemplateDTO {
    private UUID id;
    private UUID entranceId;
    private String name;
    private Double amount;
    private CalculationMethod calculationMethod;
}
