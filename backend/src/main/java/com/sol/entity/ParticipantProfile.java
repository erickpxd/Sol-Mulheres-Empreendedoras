package com.sol.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "participant_profiles")
@AllArgsConstructor
@NoArgsConstructor
public class ParticipantProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 160)
    private String nomeCompleto;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(nullable = false, length = 30)
    private String telefone;

    @Column(nullable = false, unique = true, length = 14)
    private String cpf;

    @Column(nullable = false)
    private LocalDate dataNascimento;

    @Column(nullable = false)
    private Integer idade;

    @Column(nullable = false, length = 180)
    private String rua;

    @Column(nullable = false, length = 120)
    private String bairro;

    @Column(nullable = false, length = 120)
    private String cidade;

    @Column(nullable = false, length = 12)
    private String cep;

    @Column(nullable = false, length = 80)
    private String nivelEscolaridade;

    @Column(length = 180)
    private String nomeEmpresa;

    @Column(length = 18)
    private String cnpj;

    @Column(length = 120)
    private String segmento;

    @Column(columnDefinition = "TEXT")
    private String produtosOuServicos;

    @Column(nullable = false)
    private Boolean aceiteLgpd;
}
