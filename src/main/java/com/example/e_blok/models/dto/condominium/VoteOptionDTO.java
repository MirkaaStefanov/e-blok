package com.example.e_blok.models.dto.condominium;

import lombok.Data;
import java.util.UUID;

@Data
public class VoteOptionDTO {
    private UUID id;
    private UUID pollId;
    private String optionText;
}
