package com.example.e_blok.models.dto.condominium;

import lombok.Data;
import java.util.UUID;

@Data
public class SimpleApartmentDTO {
    private UUID id;
    private UUID entranceId;
    private String apartmentNumber;
    private Integer floor;
    private Integer residentsCount;
    private Double idealPartsPercentage;
}
