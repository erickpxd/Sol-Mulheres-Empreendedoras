package com.sol.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "testimonials")
@AllArgsConstructor
@NoArgsConstructor
public class Testimonial extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 120)
    private String cargo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String depoimento;

    @Column(length = 500)
    private String fotoUrl;
}
