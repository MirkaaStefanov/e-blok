package com.example.e_blok.services;

import com.example.e_blok.models.dto.condominium.ApartmentDTO;

import java.util.List;
import java.util.UUID;

public interface ApartmentService {
    ApartmentDTO createApartment(UUID entranceId, String number, Integer floor, Integer residentsCount,
            Double idealParts);

    List<ApartmentDTO> getApartmentsByEntrance(UUID entranceId);

    ApartmentDTO updateApartment(UUID apartmentId, String number, Integer floor, Integer residentsCount,
            Double idealParts);

    ApartmentDTO joinApartment(UUID apartmentId, UUID userId);
}
