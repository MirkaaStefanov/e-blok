package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.Entrance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EntranceRepository extends JpaRepository<Entrance, UUID> {
    Optional<Entrance> findByInviteCode(String inviteCode);

    Optional<Entrance> findByAdmin_Id(UUID adminId);

    List<Entrance> findAllByAdmin_Id(UUID adminId);
}
