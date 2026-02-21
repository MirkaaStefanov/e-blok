package com.example.e_blok.services.impl;

import com.example.e_blok.enums.PollStatus;
import com.example.e_blok.models.dto.condominium.PollDTO;
import com.example.e_blok.models.dto.condominium.UserVoteDTO;
import com.example.e_blok.models.entity.*;
import com.example.e_blok.repositories.*;
import com.example.e_blok.services.VotingService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VotingServiceImpl implements VotingService {

    private final PollRepository pollRepository;
    private final VoteOptionRepository voteOptionRepository;
    private final UserVoteRepository userVoteRepository;
    private final EntranceRepository entranceRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public PollDTO createPoll(UUID entranceId, String question, List<String> options, int daysActive) {
        Entrance entrance = entranceRepository.findById(entranceId)
                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));

        Poll poll = new Poll();
        poll.setEntrance(entrance);
        poll.setQuestion(question);
        poll.setCreatedAt(LocalDateTime.now());
        poll.setEndDate(LocalDateTime.now().plusDays(daysActive));
        poll.setStatus(PollStatus.ACTIVE);

        Poll savedPoll = pollRepository.save(poll);

        for (String optionText : options) {
            VoteOption option = new VoteOption();
            option.setPoll(savedPoll);
            option.setOptionText(optionText);
            voteOptionRepository.save(option);
        }

        return modelMapper.map(savedPoll, PollDTO.class);
    }

    @Override
    public List<PollDTO> getActivePolls(UUID entranceId) {
        return pollRepository.findByEntranceIdAndStatus(entranceId, PollStatus.ACTIVE).stream()
                .map(poll -> modelMapper.map(poll, PollDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserVoteDTO castVote(UUID pollId, UUID userId, UUID optionId) {
        if (userVoteRepository.existsByPollIdAndUserId(pollId, userId)) {
            throw new IllegalStateException("User has already voted in this poll");
        }

        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new IllegalArgumentException("Poll not found"));

        if (poll.getStatus() == PollStatus.CLOSED || poll.getEndDate().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Poll is closed");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        VoteOption option = voteOptionRepository.findById(optionId)
                .orElseThrow(() -> new IllegalArgumentException("Option not found"));

        if (!option.getPoll().getId().equals(poll.getId())) {
            throw new IllegalArgumentException("Option does not belong to this poll");
        }

        UserVote userVote = new UserVote();
        userVote.setPoll(poll);
        userVote.setUser(user);
        userVote.setVoteOption(option);

        UserVote saved = userVoteRepository.save(userVote);
        return modelMapper.map(saved, UserVoteDTO.class);
    }
}
