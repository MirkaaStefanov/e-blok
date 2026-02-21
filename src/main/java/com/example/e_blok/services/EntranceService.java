package com.example.e_blok.services;

import com.example.e_blok.models.dto.condominium.EntranceDTO;
import java.util.UUID;

public interface EntranceService {
    EntranceDTO createEntrance(String name, String address, UUID adminId);

    EntranceDTO getByInviteCode(String inviteCode);

    EntranceDTO getById(UUID id);

    EntranceDTO getManagedEntrance(UUID adminId);

    java.util.List<EntranceDTO> getMyEntrances(UUID userId);
}
