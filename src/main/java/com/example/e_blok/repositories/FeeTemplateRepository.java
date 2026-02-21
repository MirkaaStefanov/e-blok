package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.FeeTemplate;
import com.example.e_blok.models.entity.Entrance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface FeeTemplateRepository extends JpaRepository<FeeTemplate, UUID> {
    List<FeeTemplate> findByEntrance(Entrance entrance);

    List<FeeTemplate> findByEntranceId(UUID entranceId);
}
