package com.example.e_blok.models.entity;

import com.example.e_blok.models.baseEntity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apartments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Apartment extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "entrance_id", nullable = false)
    private Entrance entrance;

    @Column(nullable = false)
    private String apartmentNumber;

    @Column(nullable = false)
    private Integer floor;

    @Column(nullable = false)
    private Integer residentsCount;

    @Column(nullable = false)
    private Double idealPartsPercentage;

    @Builder.Default
    @ManyToMany(mappedBy = "apartments")
    private List<User> users = new ArrayList<>();
}
