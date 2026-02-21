package com.example.e_blok.models.dto.condominium;

import com.example.e_blok.models.dto.auth.PublicUserDTO;
import lombok.Data;
import java.util.UUID;

@Data
public class EntranceDTO {
    private UUID id;
    private String name;
    private String address;
    private String inviteCode;
    private PublicUserDTO admin;
}
