package com.example.e_blok.repositories;

import com.example.e_blok.models.entity.Apartment;
import com.example.e_blok.models.entity.Entrance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, UUID> {
    List<Apartment> findByEntrance(Entrance entrance);

    List<Apartment> findByEntranceId(UUID entranceId);
}
