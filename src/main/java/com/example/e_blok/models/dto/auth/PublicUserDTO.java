package com.example.e_blok.models.dto.auth;

import com.example.e_blok.enums.Role;
import com.example.e_blok.models.dto.condominium.SimpleApartmentDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicUserDTO {
    private UUID id;
    private String name;
    private String surname;
    private String email;
    private Role role;
    private List<SimpleApartmentDTO> apartments;
}
