package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.enums.PollStatus;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PollDTO {
    private UUID id;
    private UUID entranceId;
    private String question;
    private LocalDateTime createdAt;
    private LocalDateTime endDate;
    private PollStatus status;
}
