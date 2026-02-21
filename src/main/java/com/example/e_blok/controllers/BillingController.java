package com.example.e_blok.controllers;

import com.example.e_blok.models.dto.condominium.FeeTemplateDTO;
import com.example.e_blok.models.dto.condominium.MonthlyObligationDTO;
import com.example.e_blok.models.dto.condominium.TransactionDTO;
import com.example.e_blok.services.BillingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/billing")
@RequiredArgsConstructor
public class BillingController {

    private final BillingService billingService;

    @PostMapping("/entrance/{entranceId}/fees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeeTemplateDTO> createFeeTemplate(
            @PathVariable UUID entranceId,
            @RequestParam String name,
            @RequestParam Double amount,
            @RequestParam String calcMethod) {
        return ResponseEntity.ok(billingService.createFeeTemplate(entranceId, name, amount, calcMethod));
    }

    @PostMapping("/entrance/{entranceId}/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MonthlyObligationDTO>> generateObligations(
            @PathVariable UUID entranceId,
            @RequestParam Integer month,
            @RequestParam Integer year) {
        return ResponseEntity.ok(billingService.generateMonthlyObligations(entranceId, month, year));
    }

    @GetMapping("/apartment/{apartmentId}/unpaid")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<List<MonthlyObligationDTO>> getUnpaidObligations(@PathVariable UUID apartmentId) {
        return ResponseEntity.ok(billingService.getUnpaidObligations(apartmentId));
    }

    @PostMapping("/obligations/{obligationId}/pay")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<TransactionDTO> payObligation(@PathVariable UUID obligationId,
            java.security.Principal principal) {
        return ResponseEntity.ok(billingService.payObligation(obligationId, principal.getName()));
    }

    @PostMapping("/obligations/{obligationId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionDTO> approveObligation(@PathVariable UUID obligationId) {
        return ResponseEntity.ok(billingService.approveObligation(obligationId));
    }

    @PostMapping("/obligations/{obligationId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MonthlyObligationDTO> rejectObligation(@PathVariable UUID obligationId) {
        return ResponseEntity.ok(billingService.rejectObligation(obligationId));
    }

    @PostMapping("/obligations/{obligationId}/mark-paid")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionDTO> markObligationAsPaid(@PathVariable UUID obligationId) {
        return ResponseEntity.ok(billingService.markObligationAsPaid(obligationId));
    }

    @GetMapping("/entrance/{entranceId}/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<MonthlyObligationDTO>> getPendingObligations(@PathVariable UUID entranceId) {
        return ResponseEntity.ok(billingService.getPendingObligations(entranceId));
    }

    @GetMapping("/entrance/{entranceId}/ledger")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<List<TransactionDTO>> getEntranceLedger(@PathVariable UUID entranceId) {
        return ResponseEntity.ok(billingService.getEntranceLedger(entranceId));
    }

    @GetMapping("/entrance/{entranceId}/fees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<FeeTemplateDTO>> getFeeTemplates(@PathVariable UUID entranceId) {
        return ResponseEntity.ok(billingService.getFeeTemplatesByEntrance(entranceId));
    }

    @GetMapping("/apartment/{apartmentId}/obligations")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<List<MonthlyObligationDTO>> getObligationsByApartment(@PathVariable UUID apartmentId) {
        return ResponseEntity.ok(billingService.getObligationsByApartment(apartmentId));
    }
}
