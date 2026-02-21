package com.example.e_blok.repositories;

import com.example.e_blok.enums.PollStatus;
import com.example.e_blok.models.entity.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PollRepository extends JpaRepository<Poll, UUID> {
    List<Poll> findByEntranceId(UUID entranceId);

    List<Poll> findByEntranceIdAndStatus(UUID entranceId, PollStatus status);
}
