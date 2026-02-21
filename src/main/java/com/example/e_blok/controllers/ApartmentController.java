package com.example.e_blok.controllers;

import com.example.e_blok.filters.JwtAuthenticationFilter;
import com.example.e_blok.models.dto.auth.PublicUserDTO;
import com.example.e_blok.models.dto.condominium.ApartmentDTO;
import com.example.e_blok.services.ApartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/apartments")
@RequiredArgsConstructor
public class ApartmentController {

    private final ApartmentService apartmentService;

    @PostMapping("/entrance/{entranceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApartmentDTO> createApartment(
            @PathVariable UUID entranceId,
            @RequestParam String number,
            @RequestParam Integer floor,
            @RequestParam Integer residentsCount,
            @RequestParam Double idealParts) {
        return ResponseEntity
                .ok(apartmentService.createApartment(entranceId, number, floor, residentsCount, idealParts));
    }

    @GetMapping("/entrance/{entranceId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('USER') or hasRole('RESIDENT')")
    public ResponseEntity<List<ApartmentDTO>> getEntranceApartments(@PathVariable UUID entranceId) {
        return ResponseEntity.ok(apartmentService.getApartmentsByEntrance(entranceId));
    }

    @PostMapping("/{apartmentId}/claim")
    @PreAuthorize("hasRole('USER') or hasRole('RESIDENT')")
    public ResponseEntity<ApartmentDTO> claimApartment(
            @PathVariable UUID apartmentId,
            HttpServletRequest request) {
        PublicUserDTO user = (PublicUserDTO) request.getAttribute(JwtAuthenticationFilter.USER_KEY);
        return ResponseEntity.ok(apartmentService.joinApartment(apartmentId, user.getId()));
    }

    @PutMapping("/{apartmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApartmentDTO> updateApartment(
            @PathVariable UUID apartmentId,
            @RequestParam(required = false) String number,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Integer residentsCount,
            @RequestParam(required = false) Double idealParts) {
        return ResponseEntity
                .ok(apartmentService.updateApartment(apartmentId, number, floor, residentsCount, idealParts));
    }
}
