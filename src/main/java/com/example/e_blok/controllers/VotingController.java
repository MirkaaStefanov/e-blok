package com.example.e_blok.controllers;

import com.example.e_blok.filters.JwtAuthenticationFilter;
import com.example.e_blok.models.dto.auth.PublicUserDTO;
import com.example.e_blok.models.dto.condominium.PollDTO;
import com.example.e_blok.models.dto.condominium.UserVoteDTO;
import com.example.e_blok.services.VotingService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/voting")
@RequiredArgsConstructor
public class VotingController {

    private final VotingService votingService;

    @PostMapping("/entrance/{entranceId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PollDTO> createPoll(
            @PathVariable UUID entranceId,
            @RequestParam String question,
            @RequestParam List<String> options,
            @RequestParam int daysActive) {
        return ResponseEntity.ok(votingService.createPoll(entranceId, question, options, daysActive));
    }

    @GetMapping("/entrance/{entranceId}/active")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<List<PollDTO>> getActivePolls(@PathVariable UUID entranceId) {
        return ResponseEntity.ok(votingService.getActivePolls(entranceId));
    }

    @PostMapping("/polls/{pollId}/vote/{optionId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RESIDENT') or hasRole('USER')")
    public ResponseEntity<UserVoteDTO> castVote(
            @PathVariable UUID pollId,
            @PathVariable UUID optionId,
            HttpServletRequest request) {
        PublicUserDTO user = (PublicUserDTO) request.getAttribute(JwtAuthenticationFilter.USER_KEY);
        return ResponseEntity.ok(votingService.castVote(pollId, user.getId(), optionId));
    }
}
