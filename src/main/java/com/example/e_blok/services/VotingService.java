package com.example.e_blok.services;

import com.example.e_blok.models.dto.condominium.PollDTO;
import com.example.e_blok.models.dto.condominium.UserVoteDTO;

import java.util.List;
import java.util.UUID;

public interface VotingService {
    PollDTO createPoll(UUID entranceId, String question, List<String> options, int daysActive);

    List<PollDTO> getActivePolls(UUID entranceId);

    UserVoteDTO castVote(UUID pollId, UUID userId, UUID optionId);
}
