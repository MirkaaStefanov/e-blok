package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.VoteOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface VoteOptionRepository extends JpaRepository<VoteOption, UUID> {
    List<VoteOption> findByPollId(UUID pollId);
}
