package com.example.e_blok;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.modelmapper.ModelMapper;
import com.example.e_blok.models.entity.*;
import com.example.e_blok.models.dto.auth.*;
import com.example.e_blok.models.dto.condominium.*;
import java.util.*;

@SpringBootTest
public class MappingTest {
    @Autowired
    private ModelMapper modelMapper;

    @Test
    public void testMapping() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@test.com");
        
        Entrance ent = new Entrance();
        ent.setId(UUID.randomUUID());
        ent.setName("Ent A");

        Apartment apt = new Apartment();
        System.out.println("Apartment UUID: " + UUID.randomUUID());
        System.out.println("Ent UUID: " + ent.getId());
        apt.setId(UUID.randomUUID());
        apt.setEntrance(ent);
        apt.setApartmentNumber("1A");

        user.setApartments(List.of(apt));

        PublicUserDTO dto = modelMapper.map(user, PublicUserDTO.class);
        System.out.println("DTO apartments: " + dto.getApartments());
        if (dto.getApartments() != null && !dto.getApartments().isEmpty()) {
            System.out.println("Apt 0 entranceId: " + dto.getApartments().get(0).getEntranceId());
        }
    }
}
