package com.example.e_blok.services.impl;

import com.example.e_blok.models.dto.condominium.ApartmentDTO;
import com.example.e_blok.models.entity.Apartment;
import com.example.e_blok.models.entity.Entrance;
import com.example.e_blok.models.entity.User;
import com.example.e_blok.repositories.ApartmentRepository;
import com.example.e_blok.repositories.EntranceRepository;
import com.example.e_blok.repositories.UserRepository;
import com.example.e_blok.services.ApartmentService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApartmentServiceImpl implements ApartmentService {

        private final ApartmentRepository apartmentRepository;
        private final EntranceRepository entranceRepository;
        private final UserRepository userRepository;
        private final ModelMapper modelMapper;

        @Override
        @Transactional
        public ApartmentDTO createApartment(UUID entranceId, String number, Integer floor, Integer residentsCount,
                        Double idealParts) {
                Entrance entrance = entranceRepository.findById(entranceId)
                                .orElseThrow(() -> new IllegalArgumentException("Entrance not found"));

                Apartment apartment = new Apartment();
                apartment.setEntrance(entrance);
                apartment.setApartmentNumber(number);
                apartment.setFloor(floor);
                apartment.setResidentsCount(residentsCount);
                apartment.setIdealPartsPercentage(idealParts);

                Apartment saved = apartmentRepository.save(apartment);
                return modelMapper.map(saved, ApartmentDTO.class);
        }

        @Override
        @Transactional
        public ApartmentDTO updateApartment(UUID apartmentId, String number, Integer floor, Integer residentsCount,
                        Double idealParts) {
                Apartment apartment = apartmentRepository.findById(apartmentId)
                                .orElseThrow(() -> new IllegalArgumentException("Apartment not found"));

                if (number != null && !number.trim().isEmpty()) {
                        apartment.setApartmentNumber(number);
                }
                if (floor != null) {
                        apartment.setFloor(floor);
                }
                if (residentsCount != null) {
                        apartment.setResidentsCount(residentsCount);
                }
                if (idealParts != null) {
                        apartment.setIdealPartsPercentage(idealParts);
                }

                Apartment saved = apartmentRepository.save(apartment);
                return modelMapper.map(saved, ApartmentDTO.class);
        }

        @Override
        public List<ApartmentDTO> getApartmentsByEntrance(UUID entranceId) {
                return apartmentRepository.findByEntranceId(entranceId).stream()
                                .map(apt -> modelMapper.map(apt, ApartmentDTO.class))
                                .collect(Collectors.toList());
        }

        @Override
        @Transactional
        public ApartmentDTO joinApartment(UUID apartmentId, UUID userId) {
                Apartment apartment = apartmentRepository.findById(apartmentId)
                                .orElseThrow(() -> new IllegalArgumentException("Apartment not found"));
                User user = userRepository.findById(userId)
                                .orElseThrow(() -> new IllegalArgumentException("User not found"));

                if (!apartment.getUsers().contains(user)) {
                        apartment.getUsers().add(user);
                }
                Apartment saved = apartmentRepository.save(apartment);

                if (!user.getApartments().contains(saved)) {
                        user.getApartments().add(saved);
                }
                userRepository.save(user);

                return modelMapper.map(saved, ApartmentDTO.class);
        }
}
