package com.example.e_blok.services.impl;

import com.example.e_blok.enums.CalculationMethod;
import com.example.e_blok.models.dto.condominium.FeeTemplateDTO;
import com.example.e_blok.models.dto.condominium.MonthlyObligationDTO;
import com.example.e_blok.models.dto.condominium.TransactionDTO;
import com.example.e_blok.models.entity.*;
import com.example.e_blok.enums.PaymentStatus;
import com.example.e_blok.repositories.*;
import com.example.e_blok.services.BillingService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BillingServiceImpl implements BillingService {

    private final FeeTemplateRepository feeTemplateRepository;
    private final MonthlyObligationRepository monthlyObligationRepository;
    private final TransactionRepository transactionRepository;
    private final EntranceRepository entranceRepository;
    private final ApartmentRepository apartmentRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public FeeTemplateDTO createFeeTemplate(UUID entranceId, String name, Double amount, String calcMethod) {
        Entrance entrance = entranceRepository.findById(entranceId)
                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));

        FeeTemplate fee = new FeeTemplate();
        fee.setEntrance(entrance);
        fee.setName(name);
        fee.setAmount(amount);
        fee.setCalculationMethod(CalculationMethod.valueOf(calcMethod));

        FeeTemplate saved = feeTemplateRepository.save(fee);
        return modelMapper.map(saved, FeeTemplateDTO.class);
    }

    @Override
    @Transactional
    public List<MonthlyObligationDTO> generateMonthlyObligations(UUID entranceId, Integer month, Integer year) {
        Entrance entrance = entranceRepository.findById(entranceId)
                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));

        List<FeeTemplate> templates = feeTemplateRepository.findByEntrance(entrance);
        List<Apartment> apartments = apartmentRepository.findByEntrance(entrance);

        List<MonthlyObligation> newObligations = new ArrayList<>();

        // Pre-calculate totals for total-based pricing
        int totalResidents = apartments.stream().mapToInt(Apartment::getResidentsCount).sum();
        double totalIdealParts = apartments.stream().mapToDouble(Apartment::getIdealPartsPercentage).sum();
        int totalApartments = apartments.size();

        for (Apartment apt : apartments) {
            for (FeeTemplate template : templates) {
                // Check if already exists to prevent duplicate billing
                if (monthlyObligationRepository.existsByApartmentIdAndFeeTemplateIdAndMonthAndYear(apt.getId(),
                        template.getId(), month, year)) {
                    continue;
                }

                double calculatedAmount = 0.0;
                switch (template.getCalculationMethod()) {
                    case PER_PERSON:
                        calculatedAmount = apt.getResidentsCount() * template.getAmount();
                        break;
                    case PERCENTAGE_IDEAL_PARTS:
                        calculatedAmount = (apt.getIdealPartsPercentage() / 100.0) * template.getAmount();
                        break;
                    case EQUAL_SPLIT_TOTAL:
                        calculatedAmount = totalApartments > 0 ? (template.getAmount() / totalApartments) : 0;
                        break;
                    case PROPORTIONAL_RESIDENTS_TOTAL:
                        calculatedAmount = totalResidents > 0
                                ? (template.getAmount() * apt.getResidentsCount() / totalResidents)
                                : 0;
                        break;
                    case PROPORTIONAL_IDEAL_PARTS_TOTAL:
                        calculatedAmount = totalIdealParts > 0
                                ? (template.getAmount() * apt.getIdealPartsPercentage() / totalIdealParts)
                                : 0;
                        break;
                    case PER_APARTMENT:
                    default:
                        calculatedAmount = template.getAmount();
                        break;
                }

                MonthlyObligation obligation = new MonthlyObligation();
                obligation.setApartment(apt);
                obligation.setFeeTemplate(template);
                obligation.setMonth(month);
                obligation.setYear(year);
                obligation.setTotalAmount(Math.round(calculatedAmount * 100.0) / 100.0); // round to 2 decimals
                obligation.setStatus(PaymentStatus.UNPAID);

                newObligations.add(monthlyObligationRepository.save(obligation));
            }
        }

        return newObligations.stream()
                .map(obl -> modelMapper.map(obl, MonthlyObligationDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<FeeTemplateDTO> getFeeTemplatesByEntrance(UUID entranceId) {
        Entrance entrance = entranceRepository.findById(entranceId)
                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));

        return feeTemplateRepository.findByEntrance(entrance).stream()
                .map(fee -> modelMapper.map(fee, FeeTemplateDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<MonthlyObligationDTO> getObligationsByApartment(UUID apartmentId) {
        return monthlyObligationRepository.findByApartmentId(apartmentId).stream()
                .map(obl -> modelMapper.map(obl, MonthlyObligationDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<MonthlyObligationDTO> getUnpaidObligations(UUID apartmentId) {
        return monthlyObligationRepository.findByApartmentIdAndStatusNot(apartmentId, PaymentStatus.PAID).stream()
                .map(obl -> modelMapper.map(obl, MonthlyObligationDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TransactionDTO payObligation(UUID obligationId, String userEmail) {
        // User triggers payment (moves to PENDING)
        MonthlyObligation obligation = monthlyObligationRepository.findById(obligationId)
                .orElseThrow(() -> new IllegalArgumentException("Obligation not found"));

        if (obligation.getStatus() == PaymentStatus.PAID || obligation.getStatus() == PaymentStatus.PENDING) {
            throw new IllegalStateException("Obligation is already paid or pending approval");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        obligation.setStatus(PaymentStatus.PENDING);
        obligation.setPaidBy(user);
        monthlyObligationRepository.save(obligation);

        // We don't generate a transaction until Admin approves it.
        return null;
    }

    @Override
    @Transactional
    public TransactionDTO approveObligation(UUID obligationId) {
        MonthlyObligation obligation = monthlyObligationRepository.findById(obligationId)
                .orElseThrow(() -> new IllegalArgumentException("Obligation not found"));

        if (obligation.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Obligation is not pending approval");
        }

        obligation.setStatus(PaymentStatus.PAID);
        monthlyObligationRepository.save(obligation);

        return createTransaction(obligation, "Approved payment for ");
    }

    @Override
    @Transactional
    public MonthlyObligationDTO rejectObligation(UUID obligationId) {
        MonthlyObligation obligation = monthlyObligationRepository.findById(obligationId)
                .orElseThrow(() -> new IllegalArgumentException("Obligation not found"));

        if (obligation.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalStateException("Obligation is not pending approval");
        }

        obligation.setStatus(PaymentStatus.UNPAID);
        MonthlyObligation saved = monthlyObligationRepository.save(obligation);
        return modelMapper.map(saved, MonthlyObligationDTO.class);
    }

    @Override
    @Transactional
    public TransactionDTO markObligationAsPaid(UUID obligationId) {
        MonthlyObligation obligation = monthlyObligationRepository.findById(obligationId)
                .orElseThrow(() -> new IllegalArgumentException("Obligation not found"));

        if (obligation.getStatus() == PaymentStatus.PAID) {
            throw new IllegalStateException("Obligation is already paid");
        }

        obligation.setStatus(PaymentStatus.PAID);
        monthlyObligationRepository.save(obligation);

        return createTransaction(obligation, "Marked as paid: ");
    }

    @Override
    public List<MonthlyObligationDTO> getPendingObligations(UUID entranceId) {
        return monthlyObligationRepository.findByApartmentEntranceIdAndStatus(entranceId, PaymentStatus.PENDING)
                .stream()
                .map(obl -> modelMapper.map(obl, MonthlyObligationDTO.class))
                .collect(Collectors.toList());
    }

    private TransactionDTO createTransaction(MonthlyObligation obligation, String prefix) {
        Transaction transaction = new Transaction();
        transaction.setApartment(obligation.getApartment());
        transaction.setAmountPaid(obligation.getTotalAmount());
        transaction.setPaymentDate(LocalDateTime.now());
        transaction.setDescription(prefix + obligation.getFeeTemplate().getName() + " for " + obligation.getMonth()
                + "/" + obligation.getYear());

        Transaction savedTx = transactionRepository.save(transaction);
        return modelMapper.map(savedTx, TransactionDTO.class);
    }

    @Override
    public List<TransactionDTO> getEntranceLedger(UUID entranceId) {
        return transactionRepository.findByApartmentEntranceId(entranceId).stream()
                .map(tx -> modelMapper.map(tx, TransactionDTO.class))
                .collect(Collectors.toList());
    }
}
