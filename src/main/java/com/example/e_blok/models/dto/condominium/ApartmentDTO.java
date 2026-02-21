package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.models.dto.auth.PublicUserDTO;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class ApartmentDTO {
    private UUID id;
    private UUID entranceId;
    private String apartmentNumber;
    private Integer floor;
    private Integer residentsCount;
    private Double idealPartsPercentage;
    private List<PublicUserDTO> users;
}
