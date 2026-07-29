package com.sol;

import com.sol.dto.CourseRequestDTO;
import com.sol.dto.ParticipantProfileRequestDTO;
import com.sol.dto.SocioEconomicQuestionnaireRequestDTO;
import com.sol.entity.Course;
import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.ParticipantProfile;
import com.sol.entity.Partner;
import com.sol.entity.Role;
import com.sol.entity.SocioEconomicQuestionnaire;
import com.sol.entity.Testimonial;
import com.sol.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static User user(UUID id, String email, Role role) {
        User user = new User();
        user.setId(id);
        user.setNome("Maria Silva");
        user.setEmail(email);
        user.setSenha("hashed-password");
        user.setRole(role);
        setAudit(user);
        return user;
    }

    public static Course course(UUID id) {
        Course course = new Course();
        course.setId(id);
        course.setTitulo("Marketing Digital");
        course.setDescricao("Curso para empreendedoras");
        course.setImagemUrl("https://cdn.example.com/course.jpg");
        course.setDataInicio(LocalDate.of(2026, 7, 1));
        course.setDataFim(LocalDate.of(2026, 7, 15));
        course.setVagas(30);
        setAudit(course);
        return course;
    }

    public static CourseRequestDTO courseRequest(LocalDate start, LocalDate end) {
        return new CourseRequestDTO(
                "Marketing Digital",
                "Curso para empreendedoras",
                "https://cdn.example.com/course.jpg",
                start,
                end,
                30
        );
    }

    public static Enrollment enrollment(UUID id, User user, Course course, EnrollmentStatus status) {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(id);
        enrollment.setUser(user);
        enrollment.setCourse(course);
        enrollment.setStatus(status);
        enrollment.setDataInscricao(LocalDateTime.of(2026, 6, 14, 10, 30));
        setAudit(enrollment);
        return enrollment;
    }

    public static ParticipantProfile participantProfile(UUID id, User user) {
        ParticipantProfile profile = new ParticipantProfile();
        profile.setId(id);
        profile.setUser(user);
        profile.setNomeCompleto("Maria Silva Santos");
        profile.setEmail(user.getEmail());
        profile.setTelefone("81999990000");
        profile.setCpf("12345678901");
        profile.setDataNascimento(LocalDate.of(1990, 5, 20));
        profile.setIdade(36);
        profile.setRua("Rua das Flores, 100");
        profile.setBairro("Boa Vista");
        profile.setCidade("Recife");
        profile.setCep("50000000");
        profile.setNivelEscolaridade("Ensino medio completo");
        profile.setNomeEmpresa("Doces da Maria");
        profile.setCnpj("12345678000190");
        profile.setSegmento("Alimentacao");
        profile.setProdutosOuServicos("Bolos e doces");
        profile.setAceiteLgpd(true);
        setAudit(profile);
        user.setParticipantProfile(profile);
        return profile;
    }

    public static ParticipantProfileRequestDTO participantProfileRequest(String cpf) {
        return new ParticipantProfileRequestDTO(
                "Maria Silva Santos",
                "maria@example.com",
                "81999990000",
                cpf,
                LocalDate.of(1990, 5, 20),
                36,
                "Rua das Flores, 100",
                "Boa Vista",
                "Recife",
                "50000000",
                "Ensino medio completo",
                "Doces da Maria",
                "12345678000190",
                "Alimentacao",
                "Bolos e doces",
                true
        );
    }

    public static SocioEconomicQuestionnaireRequestDTO questionnaireRequest() {
        return new SocioEconomicQuestionnaireRequestDTO(
                "Solteira",
                "Parda",
                "Nao se aplica",
                false,
                null,
                "Boa Vista, Recife",
                2,
                "Urbana",
                "Ensino medio completo",
                true,
                "Curso de vendas online",
                false,
                null,
                BigDecimal.valueOf(1500),
                BigDecimal.valueOf(3200),
                "Vendas do negocio",
                "Propria",
                "Internet, agua, energia",
                "Alimentacao",
                "1 a 3 anos",
                false,
                1,
                BigDecimal.valueOf(2500),
                false,
                true,
                "Falta de garantias",
                true,
                "Celular e redes sociais",
                true,
                "Instagram, WhatsApp",
                false,
                true,
                true,
                "Acesso a credito",
                "Aumentar vendas",
                "Aprender gestao",
                false,
                false,
                true,
                "Divide tempo entre casa e negocio",
                "Mais confiante",
                true
        );
    }

    public static SocioEconomicQuestionnaire questionnaire(UUID id, Enrollment enrollment) {
        SocioEconomicQuestionnaire questionnaire = new SocioEconomicQuestionnaire();
        questionnaire.setId(id);
        questionnaire.setEnrollment(enrollment);
        questionnaire.setEstadoCivil("Solteira");
        questionnaire.setRacaCor("Parda");
        questionnaire.setPossuiDeficiencia(false);
        questionnaire.setQuantidadeFilhosDependentes(2);
        questionnaire.setZonaResidencia("Urbana");
        questionnaire.setGrauEscolaridade("Ensino medio completo");
        questionnaire.setFezCursoCapacitacao(true);
        questionnaire.setParticipouProgramaEmpreendedorismo(false);
        questionnaire.setRendaMensalIndividual(BigDecimal.valueOf(1500));
        questionnaire.setRendaMensalFamiliar(BigDecimal.valueOf(3200));
        questionnaire.setNegocioFormalizado(false);
        questionnaire.setQuantidadePessoasTrabalham(1);
        questionnaire.setFaturamentoMensal(BigDecimal.valueOf(2500));
        questionnaire.setRecebeuApoioFinanceiro(false);
        questionnaire.setDificuldadeCredito(true);
        questionnaire.setFezInvestimentoNegocio(true);
        questionnaire.setUsaRedesSociais(true);
        questionnaire.setParticipaAssociacao(false);
        questionnaire.setRecebeApoioFamiliaComunidade(true);
        questionnaire.setAcreditaRedeApoio(true);
        questionnaire.setRendaOuQualidadeMelhorou(false);
        questionnaire.setGeraEmpregos(false);
        questionnaire.setSofreuPreconceitoGenero(true);
        questionnaire.setAceiteLgpd(true);
        setAudit(questionnaire);
        enrollment.setSocioEconomicQuestionnaire(questionnaire);
        return questionnaire;
    }

    public static Partner partner(UUID id) {
        Partner partner = new Partner();
        partner.setId(id);
        partner.setNome("Parceiro SOL");
        partner.setImagemUrl("https://cdn.example.com/partner.jpg");
        setAudit(partner);
        return partner;
    }

    public static Testimonial testimonial(UUID id) {
        Testimonial testimonial = new Testimonial();
        testimonial.setId(id);
        testimonial.setNome("Ana");
        testimonial.setCargo("Empreendedora");
        testimonial.setDepoimento("O programa ajudou meu negocio.");
        testimonial.setFotoUrl("https://cdn.example.com/testimonial.jpg");
        setAudit(testimonial);
        return testimonial;
    }

    private static void setAudit(com.sol.entity.BaseEntity entity) {
        entity.setCreatedAt(LocalDateTime.of(2026, 6, 1, 9, 0));
        entity.setUpdatedAt(LocalDateTime.of(2026, 6, 1, 9, 0));
    }
}
