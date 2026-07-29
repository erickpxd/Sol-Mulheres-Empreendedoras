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
@Table(name = "partners")
@AllArgsConstructor
@NoArgsConstructor
public class Partner extends BaseEntity {

    @Column(nullable = false, length = 160)
    private String nome;

    @Column(length = 500)
    private String imagemUrl;
}
