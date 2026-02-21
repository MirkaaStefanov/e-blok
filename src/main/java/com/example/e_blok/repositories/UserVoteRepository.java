package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.UserVote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UserVoteRepository extends JpaRepository<UserVote, UUID> {
    List<UserVote> findByPollId(UUID pollId);

    boolean existsByPollIdAndUserId(UUID pollId, UUID userId);
}
