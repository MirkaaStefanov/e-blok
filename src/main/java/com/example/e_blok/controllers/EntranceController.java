package com.example.e_blok.controllers;

import com.example.e_blok.filters.JwtAuthenticationFilter;
import com.example.e_blok.models.dto.auth.PublicUserDTO;
import com.example.e_blok.models.dto.condominium.EntranceDTO;
import com.example.e_blok.services.EntranceService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/entrances")
@RequiredArgsConstructor
public class EntranceController {

    private final EntranceService entranceService;

    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @RateLimiter(name = "general_api_rate_limiter")
    public ResponseEntity<EntranceDTO> createEntrance(
            @RequestParam String name,
            @RequestParam String address,
            HttpServletRequest request) {
        PublicUserDTO user = (PublicUserDTO) request.getAttribute(JwtAuthenticationFilter.USER_KEY);
        return ResponseEntity.ok(entranceService.createEntrance(name, address, user.getId()));
    }

    @PostMapping("/join")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @RateLimiter(name = "general_api_rate_limiter")
    public ResponseEntity<EntranceDTO> joinEntrance(@RequestParam String inviteCode) {
        return ResponseEntity.ok(entranceService.getByInviteCode(inviteCode));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('RESIDENT')")
    public ResponseEntity<EntranceDTO> getEntrance(@PathVariable UUID id) {
        return ResponseEntity.ok(entranceService.getById(id));
    }

    @GetMapping("/managed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EntranceDTO> getManagedEntrance(HttpServletRequest request) {
        PublicUserDTO user = (PublicUserDTO) request.getAttribute(JwtAuthenticationFilter.USER_KEY);
        return ResponseEntity.ok(entranceService.getManagedEntrance(user.getId()));
    }

    @GetMapping("/my-entrances")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('RESIDENT')")
    public ResponseEntity<java.util.List<EntranceDTO>> getMyEntrances(HttpServletRequest request) {
        PublicUserDTO user = (PublicUserDTO) request.getAttribute(JwtAuthenticationFilter.USER_KEY);
        return ResponseEntity.ok(entranceService.getMyEntrances(user.getId()));
    }
}
