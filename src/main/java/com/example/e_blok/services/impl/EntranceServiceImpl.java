package com.example.e_blok.services.impl;

import com.example.e_blok.models.dto.condominium.EntranceDTO;
import com.example.e_blok.models.entity.Entrance;
import com.example.e_blok.models.entity.User;
import com.example.e_blok.repositories.EntranceRepository;
import com.example.e_blok.repositories.UserRepository;
import com.example.e_blok.services.EntranceService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EntranceServiceImpl implements EntranceService {

    private final EntranceRepository entranceRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public EntranceDTO createEntrance(String name, String address, UUID adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Entrance entrance = new Entrance();
        entrance.setName(name);
        entrance.setAddress(address);
        // Generate a random 6-character invite code
        entrance.setInviteCode(UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        entrance.setAdmin(admin);

        Entrance saved = entranceRepository.save(entrance);

        // Update the user to have ADMIN role for this system
        admin.setRole(com.example.e_blok.enums.Role.ADMIN);
        userRepository.save(admin);

        return modelMapper.map(saved, EntranceDTO.class);
    }

    @Override
    public EntranceDTO getByInviteCode(String inviteCode) {
        Entrance entrance = entranceRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new IllegalArgumentException("Invalid invite code"));
        return modelMapper.map(entrance, EntranceDTO.class);
    }

    @Override
    public EntranceDTO getById(UUID id) {
        Entrance entrance = entranceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));
        return modelMapper.map(entrance, EntranceDTO.class);
    }

    @Override
    public EntranceDTO getManagedEntrance(UUID adminId) {
        Entrance entrance = entranceRepository.findByAdmin_Id(adminId)
                .orElseThrow(() -> new IllegalArgumentException("No managed entrance found for this user"));
        return modelMapper.map(entrance, EntranceDTO.class);
    }

    @Override
    public java.util.List<EntranceDTO> getMyEntrances(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        java.util.Set<Entrance> uniqueEntrances = new java.util.HashSet<>();

        // Add the ones they manage
        java.util.List<Entrance> managedEntrances = entranceRepository.findAllByAdmin_Id(userId);
        uniqueEntrances.addAll(managedEntrances);

        // Add any entrances related to their apartments
        if (user.getApartments() != null) {
            user.getApartments().forEach(apt -> {
                if (apt.getEntrance() != null) {
                    uniqueEntrances.add(apt.getEntrance());
                }
            });
        }

        return uniqueEntrances.stream()
                .map(e -> modelMapper.map(e, EntranceDTO.class))
                .collect(java.util.stream.Collectors.toList());
    }
}
