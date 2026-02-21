package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.models.dto.auth.PublicUserDTO;
import lombok.Data;
import java.util.UUID;

@Data
public class UserVoteDTO {
    private UUID id;
    private UUID pollId;
    private PublicUserDTO user;
    private VoteOptionDTO voteOption;
}
