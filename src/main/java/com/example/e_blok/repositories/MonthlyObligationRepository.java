package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.MonthlyObligation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

import com.example.e_blok.enums.PaymentStatus;

@Repository
public interface MonthlyObligationRepository extends JpaRepository<MonthlyObligation, UUID> {
    List<MonthlyObligation> findByApartmentId(UUID apartmentId);

    List<MonthlyObligation> findByApartmentIdAndStatusNot(UUID apartmentId, PaymentStatus status);

    List<MonthlyObligation> findByApartmentEntranceIdAndStatus(UUID entranceId, PaymentStatus status);

    boolean existsByApartmentIdAndFeeTemplateIdAndMonthAndYear(UUID apartmentId, UUID feeTemplateId, Integer month,
            Integer year);
}
