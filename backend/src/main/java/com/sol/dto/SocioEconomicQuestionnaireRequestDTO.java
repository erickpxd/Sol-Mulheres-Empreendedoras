package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SocioEconomicQuestionnaireRequestDTO(
        @Size(max = 80)
        @Schema(example = "Solteira")
        String estadoCivil,

        @Size(max = 80)
        @Schema(example = "Parda")
        String racaCor,

        @Size(max = 160)
        @Schema(example = "Nao se aplica")
        String comunidadeTradicional,

        @NotNull
        @Schema(example = "false")
        Boolean possuiDeficiencia,

        @Size(max = 160)
        @Schema(example = "")
        String qualDeficiencia,

        @Size(max = 160)
        @Schema(example = "Boa Vista, Recife")
        String bairroMunicipio,

        @Schema(example = "2")
        @Min(0)
        Integer quantidadeFilhosDependentes,

        @Size(max = 60)
        @Schema(example = "Urbana")
        String zonaResidencia,

        @Size(max = 80)
        @Schema(example = "Ensino medio completo")
        String grauEscolaridade,

        @NotNull
        @Schema(example = "true")
        Boolean fezCursoCapacitacao,

        @Schema(example = "Curso de vendas online")
        String cursosCapacitacao,

        @NotNull
        @Schema(example = "false")
        Boolean participouProgramaEmpreendedorismo,

        @Size(max = 180)
        @Schema(example = "")
        String qualPrograma,

        @Schema(example = "1500.00")
        @PositiveOrZero
        BigDecimal rendaMensalIndividual,

        @Schema(example = "3200.00")
        @PositiveOrZero
        BigDecimal rendaMensalFamiliar,

        @Schema(example = "Vendas do negocio e apoio familiar")
        String fontesRenda,

        @Size(max = 80)
        @Schema(example = "Propria")
        String tipoMoradia,

        @Schema(example = "Internet, agua, energia")
        String acessosCasa,

        @Size(max = 120)
        @Schema(example = "Alimentacao")
        String areaNegocio,

        @Size(max = 80)
        @Schema(example = "1 a 3 anos")
        String tempoNegocio,

        @NotNull
        @Schema(example = "false")
        Boolean negocioFormalizado,

        @Schema(example = "1")
        @Min(0)
        Integer quantidadePessoasTrabalham,

        @Schema(example = "2500.00")
        @PositiveOrZero
        BigDecimal faturamentoMensal,

        @NotNull
        @Schema(example = "false")
        Boolean recebeuApoioFinanceiro,

        @NotNull
        @Schema(example = "true")
        Boolean dificuldadeCredito,

        @Schema(example = "Falta de garantias e historico bancario")
        String quaisDificuldadesCredito,

        @NotNull
        @Schema(example = "true")
        Boolean fezInvestimentoNegocio,

        @Schema(example = "Usa celular e redes sociais para vender")
        String acessoTecnologia,

        @NotNull
        @Schema(example = "true")
        Boolean usaRedesSociais,

        @Schema(example = "Instagram, WhatsApp")
        String redesSociaisUtilizadas,

        @NotNull
        @Schema(example = "false")
        Boolean participaAssociacao,

        @NotNull
        @Schema(example = "true")
        Boolean recebeApoioFamiliaComunidade,

        @NotNull
        @Schema(example = "true")
        Boolean acreditaRedeApoio,

        @Schema(example = "Acesso a credito e divulgacao")
        String principaisDificuldades,

        @Schema(example = "Aumentar vendas e formalizar o negocio")
        String oportunidadesCrescimento,

        @Schema(example = "Aprender gestao financeira e marketing")
        String expectativasPrograma,

        @NotNull
        @Schema(example = "false")
        Boolean rendaOuQualidadeMelhorou,

        @NotNull
        @Schema(example = "false")
        Boolean geraEmpregos,

        @NotNull
        @Schema(example = "true")
        Boolean sofreuPreconceitoGenero,

        @Schema(example = "Divide o tempo entre casa, filhos e producao")
        String divisaoTempoTarefasNegocio,

        @Schema(example = "Mais confiante para crescer")
        String sentimentoAposProjeto,

        @NotNull
        @AssertTrue
        @Schema(example = "true")
        Boolean aceiteLgpd
) {
}
