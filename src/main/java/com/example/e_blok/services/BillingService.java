package com.example.e_blok.services;

import com.example.e_blok.models.dto.condominium.FeeTemplateDTO;
import com.example.e_blok.models.dto.condominium.MonthlyObligationDTO;
import com.example.e_blok.models.dto.condominium.TransactionDTO;

import java.util.List;
import java.util.UUID;

public interface BillingService {
    FeeTemplateDTO createFeeTemplate(UUID entranceId, String name, Double amount, String calcMethod);

    List<MonthlyObligationDTO> generateMonthlyObligations(UUID entranceId, Integer month, Integer year);

    List<MonthlyObligationDTO> getUnpaidObligations(UUID apartmentId);

    List<MonthlyObligationDTO> getObligationsByApartment(UUID apartmentId);

    List<FeeTemplateDTO> getFeeTemplatesByEntrance(UUID entranceId);

    List<MonthlyObligationDTO> getPendingObligations(UUID entranceId);

    TransactionDTO payObligation(UUID obligationId, String userEmail);

    TransactionDTO approveObligation(UUID obligationId);

    MonthlyObligationDTO rejectObligation(UUID obligationId);

    TransactionDTO markObligationAsPaid(UUID obligationId);

    List<TransactionDTO> getEntranceLedger(UUID entranceId);
}
