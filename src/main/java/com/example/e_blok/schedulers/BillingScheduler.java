package com.example.e_blok.schedulers;

import com.example.e_blok.models.entity.Entrance;
import com.example.e_blok.repositories.EntranceRepository;
import com.example.e_blok.services.BillingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BillingScheduler {

    private final EntranceRepository entranceRepository;
    private final BillingService billingService;

    /**
     * Executes at 00:00:00 on the 1st day of every month.
     * Expression: "0 0 0 1 * ?" (Sec Min Hour DayOfMonth Month DayOfWeek)
     */
    @Scheduled(cron = "0 0 0 1 * ?")
    public void generateMonthlyObligationsForAllEntrances() {
        log.info("Starting automated monthly billing generation...");

        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int year = today.getYear();

        List<Entrance> allEntrances = entranceRepository.findAll();

        for (Entrance entrance : allEntrances) {
            try {
                log.info("Generating bills for entrance: {} (ID: {}) for {}/{}",
                        entrance.getName(), entrance.getId(), month, year);
                billingService.generateMonthlyObligations(entrance.getId(), month, year);
            } catch (Exception e) {
                log.error("Failed to generate bills for entrance: {} - {}", entrance.getId(), e.getMessage());
            }
        }

        log.info("Automated monthly billing generation completed.");
    }
}
