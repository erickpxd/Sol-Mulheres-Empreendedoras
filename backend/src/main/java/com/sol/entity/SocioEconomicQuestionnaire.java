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

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "socio_economic_questionnaires")
@AllArgsConstructor
@NoArgsConstructor
public class SocioEconomicQuestionnaire extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false, unique = true)
    private Enrollment enrollment;

    @Column(length = 80)
    private String estadoCivil;

    @Column(length = 80)
    private String racaCor;

    @Column(length = 160)
    private String comunidadeTradicional;

    @Column(nullable = false)
    private Boolean possuiDeficiencia;

    @Column(length = 160)
    private String qualDeficiencia;

    @Column(length = 160)
    private String bairroMunicipio;

    private Integer quantidadeFilhosDependentes;

    @Column(length = 60)
    private String zonaResidencia;

    @Column(length = 80)
    private String grauEscolaridade;

    @Column(nullable = false)
    private Boolean fezCursoCapacitacao;

    @Column(columnDefinition = "TEXT")
    private String cursosCapacitacao;

    @Column(nullable = false)
    private Boolean participouProgramaEmpreendedorismo;

    @Column(length = 180)
    private String qualPrograma;

    @Column(precision = 12, scale = 2)
    private BigDecimal rendaMensalIndividual;

    @Column(precision = 12, scale = 2)
    private BigDecimal rendaMensalFamiliar;

    @Column(columnDefinition = "TEXT")
    private String fontesRenda;

    @Column(length = 80)
    private String tipoMoradia;

    @Column(columnDefinition = "TEXT")
    private String acessosCasa;

    @Column(length = 120)
    private String areaNegocio;

    @Column(length = 80)
    private String tempoNegocio;

    @Column(nullable = false)
    private Boolean negocioFormalizado;

    private Integer quantidadePessoasTrabalham;

    @Column(precision = 12, scale = 2)
    private BigDecimal faturamentoMensal;

    @Column(nullable = false)
    private Boolean recebeuApoioFinanceiro;

    @Column(nullable = false)
    private Boolean dificuldadeCredito;

    @Column(columnDefinition = "TEXT")
    private String quaisDificuldadesCredito;

    @Column(nullable = false)
    private Boolean fezInvestimentoNegocio;

    @Column(columnDefinition = "TEXT")
    private String acessoTecnologia;

    @Column(nullable = false)
    private Boolean usaRedesSociais;

    @Column(columnDefinition = "TEXT")
    private String redesSociaisUtilizadas;

    @Column(nullable = false)
    private Boolean participaAssociacao;

    @Column(nullable = false)
    private Boolean recebeApoioFamiliaComunidade;

    @Column(nullable = false)
    private Boolean acreditaRedeApoio;

    @Column(columnDefinition = "TEXT")
    private String principaisDificuldades;

    @Column(columnDefinition = "TEXT")
    private String oportunidadesCrescimento;

    @Column(columnDefinition = "TEXT")
    private String expectativasPrograma;

    @Column(nullable = false)
    private Boolean rendaOuQualidadeMelhorou;

    @Column(nullable = false)
    private Boolean geraEmpregos;

    @Column(nullable = false)
    private Boolean sofreuPreconceitoGenero;

    @Column(columnDefinition = "TEXT")
    private String divisaoTempoTarefasNegocio;

    @Column(columnDefinition = "TEXT")
    private String sentimentoAposProjeto;

    @Column(nullable = false)
    private Boolean aceiteLgpd;
}
