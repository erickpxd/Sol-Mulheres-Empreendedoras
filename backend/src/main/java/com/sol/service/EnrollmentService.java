package com.sol.service;

import com.sol.dto.EnrollmentAdminResponseDTO;
import com.sol.dto.EnrollmentResponseDTO;
import com.sol.dto.SocioEconomicQuestionnaireRequestDTO;
import com.sol.dto.SocioEconomicQuestionnaireResponseDTO;
import com.sol.entity.Course;
import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.ParticipantProfile;
import com.sol.entity.SocioEconomicQuestionnaire;
import com.sol.entity.User;
import com.sol.exception.BusinessException;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.ParticipantProfileRepository;
import com.sol.repository.SocioEconomicQuestionnaireRepository;
import com.sol.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final SocioEconomicQuestionnaireRepository questionnaireRepository;
    private final ParticipantProfileRepository participantProfileRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final CourseService courseService;

    @Transactional
    public EnrollmentResponseDTO enrollCurrentUser(UUID courseId) {
        User user = authenticatedUserService.getCurrentUser();
        Course course = courseService.findEntityById(courseId);

        if (enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)) {
            throw new ConflictException("User is already enrolled in this course");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(user);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.PENDING_QUESTIONNAIRE);
        enrollment.setDataInscricao(java.time.LocalDateTime.now());

        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional
    public EnrollmentResponseDTO answerQuestionnaire(UUID enrollmentId, SocioEconomicQuestionnaireRequestDTO request) {
        User user = authenticatedUserService.getCurrentUser();
        Enrollment enrollment = enrollmentRepository.findByIdAndUserId(enrollmentId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found for current user"));

        if (participantProfileRepository.findByUserId(user.getId()).isEmpty()) {
            throw new BusinessException("Participant profile is required before answering the socio-economic questionnaire");
        }

        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED) {
            throw new BusinessException("Cancelled enrollments cannot receive questionnaires");
        }

        if (questionnaireRepository.existsByEnrollmentId(enrollmentId)) {
            throw new ConflictException("Questionnaire already answered for this enrollment");
        }

        SocioEconomicQuestionnaire questionnaire = createQuestionnaire(enrollment, request);
        enrollment.setSocioEconomicQuestionnaire(questionnaire);
        enrollment.setStatus(EnrollmentStatus.COMPLETED);

        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentAdminResponseDTO> findAdminEnrollments(
            EnrollmentStatus status,
            UUID courseId,
            String search,
            Pageable pageable
    ) {
        if (courseId != null) {
            courseService.findEntityById(courseId);
        }

        return enrollmentRepository.findAdminEnrollments(status, courseId, normalizeSearch(search), pageable)
                .map(this::toAdminResponse);
    }

    @Transactional(readOnly = true)
    public byte[] exportAdminEnrollments(UUID courseId, EnrollmentStatus status, String search) {
        courseService.findEntityById(courseId);

        List<EnrollmentAdminResponseDTO> enrollments = enrollmentRepository
                .findAdminEnrollmentsForExport(status, courseId, normalizeSearch(search))
                .stream()
                .map(this::toAdminResponse)
                .toList();

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("inscricoes");
            Row header = sheet.createRow(0);

            String[] columns = {
                    "Nome da usuaria", "Email", "Telefone", "CPF", "Nome da empresa", "CNPJ",
                    "Curso", "Status da inscricao", "Data da inscricao", "Questionario respondido",
                    "Estado civil", "Raca/cor", "Possui deficiencia", "Qual deficiencia",
                    "Bairro/municipio", "Quantidade filhos/dependentes", "Zona residencia", "Grau escolaridade",
                    "Fez curso capacitacao", "Cursos capacitacao", "Participou programa empreendedorismo",
                    "Qual programa", "Renda individual", "Renda familiar", "Fontes renda", "Tipo moradia",
                    "Acessos casa", "Area negocio", "Tempo negocio", "Negocio formalizado",
                    "Quantidade pessoas trabalham", "Faturamento mensal", "Recebeu apoio financeiro",
                    "Dificuldade credito", "Quais dificuldades credito", "Fez investimento negocio",
                    "Acesso tecnologia", "Usa redes sociais", "Redes sociais utilizadas", "Participa associacao",
                    "Recebe apoio familia/comunidade", "Acredita rede apoio", "Principais dificuldades",
                    "Oportunidades crescimento", "Expectativas programa", "Renda/qualidade melhorou",
                    "Gera empregos", "Sofreu preconceito genero", "Divisao tempo tarefas/negocio",
                    "Sentimento apos projeto", "Aceite LGPD questionario"
            };

            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            for (int i = 0; i < enrollments.size(); i++) {
                EnrollmentAdminResponseDTO enrollment = enrollments.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(enrollment.userName());
                row.createCell(1).setCellValue(enrollment.userEmail());
                row.createCell(2).setCellValue(nullToEmpty(enrollment.participantPhone()));
                row.createCell(3).setCellValue(nullToEmpty(enrollment.participantCpf()));
                row.createCell(4).setCellValue(nullToEmpty(enrollment.participantCompanyName()));
                row.createCell(5).setCellValue(nullToEmpty(enrollment.participantCnpj()));
                row.createCell(6).setCellValue(enrollment.courseTitle());
                row.createCell(7).setCellValue(enrollment.status().name());
                row.createCell(8).setCellValue(enrollment.dataInscricao().toString());
                row.createCell(9).setCellValue(toYesNo(enrollment.questionnaireAnswered()));
                row.createCell(10).setCellValue(nullToEmpty(enrollment.estadoCivil()));
                row.createCell(11).setCellValue(nullToEmpty(enrollment.racaCor()));
                row.createCell(12).setCellValue(toYesNo(enrollment.possuiDeficiencia()));
                row.createCell(13).setCellValue(nullToEmpty(enrollment.qualDeficiencia()));
                row.createCell(14).setCellValue(nullToEmpty(enrollment.bairroMunicipio()));
                row.createCell(15).setCellValue(intToString(enrollment.quantidadeFilhosDependentes()));
                row.createCell(16).setCellValue(nullToEmpty(enrollment.zonaResidencia()));
                row.createCell(17).setCellValue(nullToEmpty(enrollment.grauEscolaridade()));
                row.createCell(18).setCellValue(toYesNo(enrollment.fezCursoCapacitacao()));
                row.createCell(19).setCellValue(nullToEmpty(enrollment.cursosCapacitacao()));
                row.createCell(20).setCellValue(toYesNo(enrollment.participouProgramaEmpreendedorismo()));
                row.createCell(21).setCellValue(nullToEmpty(enrollment.qualPrograma()));
                row.createCell(22).setCellValue(decimalToString(enrollment.rendaMensalIndividual()));
                row.createCell(23).setCellValue(decimalToString(enrollment.rendaMensalFamiliar()));
                row.createCell(24).setCellValue(nullToEmpty(enrollment.fontesRenda()));
                row.createCell(25).setCellValue(nullToEmpty(enrollment.tipoMoradia()));
                row.createCell(26).setCellValue(nullToEmpty(enrollment.acessosCasa()));
                row.createCell(27).setCellValue(nullToEmpty(enrollment.areaNegocio()));
                row.createCell(28).setCellValue(nullToEmpty(enrollment.tempoNegocio()));
                row.createCell(29).setCellValue(toYesNo(enrollment.negocioFormalizado()));
                row.createCell(30).setCellValue(intToString(enrollment.quantidadePessoasTrabalham()));
                row.createCell(31).setCellValue(decimalToString(enrollment.faturamentoMensal()));
                row.createCell(32).setCellValue(toYesNo(enrollment.recebeuApoioFinanceiro()));
                row.createCell(33).setCellValue(toYesNo(enrollment.dificuldadeCredito()));
                row.createCell(34).setCellValue(nullToEmpty(enrollment.quaisDificuldadesCredito()));
                row.createCell(35).setCellValue(toYesNo(enrollment.fezInvestimentoNegocio()));
                row.createCell(36).setCellValue(nullToEmpty(enrollment.acessoTecnologia()));
                row.createCell(37).setCellValue(toYesNo(enrollment.usaRedesSociais()));
                row.createCell(38).setCellValue(nullToEmpty(enrollment.redesSociaisUtilizadas()));
                row.createCell(39).setCellValue(toYesNo(enrollment.participaAssociacao()));
                row.createCell(40).setCellValue(toYesNo(enrollment.recebeApoioFamiliaComunidade()));
                row.createCell(41).setCellValue(toYesNo(enrollment.acreditaRedeApoio()));
                row.createCell(42).setCellValue(nullToEmpty(enrollment.principaisDificuldades()));
                row.createCell(43).setCellValue(nullToEmpty(enrollment.oportunidadesCrescimento()));
                row.createCell(44).setCellValue(nullToEmpty(enrollment.expectativasPrograma()));
                row.createCell(45).setCellValue(toYesNo(enrollment.rendaOuQualidadeMelhorou()));
                row.createCell(46).setCellValue(toYesNo(enrollment.geraEmpregos()));
                row.createCell(47).setCellValue(toYesNo(enrollment.sofreuPreconceitoGenero()));
                row.createCell(48).setCellValue(nullToEmpty(enrollment.divisaoTempoTarefasNegocio()));
                row.createCell(49).setCellValue(nullToEmpty(enrollment.sentimentoAposProjeto()));
                row.createCell(50).setCellValue(toYesNo(enrollment.aceiteLgpdQuestionnaire()));
            }

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new BusinessException("Could not export enrollments");
        }
    }

    private SocioEconomicQuestionnaire createQuestionnaire(
            Enrollment enrollment,
            SocioEconomicQuestionnaireRequestDTO request
    ) {
        SocioEconomicQuestionnaire questionnaire = new SocioEconomicQuestionnaire();
        questionnaire.setEnrollment(enrollment);
        questionnaire.setEstadoCivil(request.estadoCivil());
        questionnaire.setRacaCor(request.racaCor());
        questionnaire.setComunidadeTradicional(request.comunidadeTradicional());
        questionnaire.setPossuiDeficiencia(request.possuiDeficiencia());
        questionnaire.setQualDeficiencia(request.qualDeficiencia());
        questionnaire.setBairroMunicipio(request.bairroMunicipio());
        questionnaire.setQuantidadeFilhosDependentes(request.quantidadeFilhosDependentes());
        questionnaire.setZonaResidencia(request.zonaResidencia());
        questionnaire.setGrauEscolaridade(request.grauEscolaridade());
        questionnaire.setFezCursoCapacitacao(request.fezCursoCapacitacao());
        questionnaire.setCursosCapacitacao(request.cursosCapacitacao());
        questionnaire.setParticipouProgramaEmpreendedorismo(request.participouProgramaEmpreendedorismo());
        questionnaire.setQualPrograma(request.qualPrograma());
        questionnaire.setRendaMensalIndividual(request.rendaMensalIndividual());
        questionnaire.setRendaMensalFamiliar(request.rendaMensalFamiliar());
        questionnaire.setFontesRenda(request.fontesRenda());
        questionnaire.setTipoMoradia(request.tipoMoradia());
        questionnaire.setAcessosCasa(request.acessosCasa());
        questionnaire.setAreaNegocio(request.areaNegocio());
        questionnaire.setTempoNegocio(request.tempoNegocio());
        questionnaire.setNegocioFormalizado(request.negocioFormalizado());
        questionnaire.setQuantidadePessoasTrabalham(request.quantidadePessoasTrabalham());
        questionnaire.setFaturamentoMensal(request.faturamentoMensal());
        questionnaire.setRecebeuApoioFinanceiro(request.recebeuApoioFinanceiro());
        questionnaire.setDificuldadeCredito(request.dificuldadeCredito());
        questionnaire.setQuaisDificuldadesCredito(request.quaisDificuldadesCredito());
        questionnaire.setFezInvestimentoNegocio(request.fezInvestimentoNegocio());
        questionnaire.setAcessoTecnologia(request.acessoTecnologia());
        questionnaire.setUsaRedesSociais(request.usaRedesSociais());
        questionnaire.setRedesSociaisUtilizadas(request.redesSociaisUtilizadas());
        questionnaire.setParticipaAssociacao(request.participaAssociacao());
        questionnaire.setRecebeApoioFamiliaComunidade(request.recebeApoioFamiliaComunidade());
        questionnaire.setAcreditaRedeApoio(request.acreditaRedeApoio());
        questionnaire.setPrincipaisDificuldades(request.principaisDificuldades());
        questionnaire.setOportunidadesCrescimento(request.oportunidadesCrescimento());
        questionnaire.setExpectativasPrograma(request.expectativasPrograma());
        questionnaire.setRendaOuQualidadeMelhorou(request.rendaOuQualidadeMelhorou());
        questionnaire.setGeraEmpregos(request.geraEmpregos());
        questionnaire.setSofreuPreconceitoGenero(request.sofreuPreconceitoGenero());
        questionnaire.setDivisaoTempoTarefasNegocio(request.divisaoTempoTarefasNegocio());
        questionnaire.setSentimentoAposProjeto(request.sentimentoAposProjeto());
        questionnaire.setAceiteLgpd(request.aceiteLgpd());
        return questionnaire;
    }

    public EnrollmentResponseDTO toResponse(Enrollment enrollment) {
        return new EnrollmentResponseDTO(
                enrollment.getId(),
                enrollment.getUser().getId(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitulo(),
                enrollment.getDataInscricao(),
                enrollment.getStatus(),
                toQuestionnaireResponse(enrollment.getSocioEconomicQuestionnaire()),
                enrollment.getCreatedAt(),
                enrollment.getUpdatedAt()
        );
    }

    private EnrollmentAdminResponseDTO toAdminResponse(Enrollment enrollment) {
        ParticipantProfile profile = enrollment.getUser().getParticipantProfile();
        SocioEconomicQuestionnaire questionnaire = enrollment.getSocioEconomicQuestionnaire();

        return new EnrollmentAdminResponseDTO(
                enrollment.getId(),
                enrollment.getUser().getId(),
                enrollment.getUser().getNome(),
                enrollment.getUser().getEmail(),
                profile == null ? null : profile.getId(),
                profile == null ? null : profile.getTelefone(),
                profile == null ? null : profile.getCpf(),
                profile == null ? null : profile.getCidade(),
                profile == null ? null : profile.getSegmento(),
                profile == null ? null : profile.getNomeEmpresa(),
                profile == null ? null : profile.getCnpj(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getTitulo(),
                enrollment.getStatus(),
                enrollment.getDataInscricao(),
                questionnaire != null,
                questionnaire == null ? null : questionnaire.getEstadoCivil(),
                questionnaire == null ? null : questionnaire.getRacaCor(),
                questionnaire == null ? null : questionnaire.getPossuiDeficiencia(),
                questionnaire == null ? null : questionnaire.getQualDeficiencia(),
                questionnaire == null ? null : questionnaire.getBairroMunicipio(),
                questionnaire == null ? null : questionnaire.getQuantidadeFilhosDependentes(),
                questionnaire == null ? null : questionnaire.getZonaResidencia(),
                questionnaire == null ? null : questionnaire.getGrauEscolaridade(),
                questionnaire == null ? null : questionnaire.getFezCursoCapacitacao(),
                questionnaire == null ? null : questionnaire.getCursosCapacitacao(),
                questionnaire == null ? null : questionnaire.getParticipouProgramaEmpreendedorismo(),
                questionnaire == null ? null : questionnaire.getQualPrograma(),
                questionnaire == null ? null : questionnaire.getRendaMensalIndividual(),
                questionnaire == null ? null : questionnaire.getRendaMensalFamiliar(),
                questionnaire == null ? null : questionnaire.getFontesRenda(),
                questionnaire == null ? null : questionnaire.getTipoMoradia(),
                questionnaire == null ? null : questionnaire.getAcessosCasa(),
                questionnaire == null ? null : questionnaire.getAreaNegocio(),
                questionnaire == null ? null : questionnaire.getTempoNegocio(),
                questionnaire == null ? null : questionnaire.getNegocioFormalizado(),
                questionnaire == null ? null : questionnaire.getQuantidadePessoasTrabalham(),
                questionnaire == null ? null : questionnaire.getFaturamentoMensal(),
                questionnaire == null ? null : questionnaire.getRecebeuApoioFinanceiro(),
                questionnaire == null ? null : questionnaire.getDificuldadeCredito(),
                questionnaire == null ? null : questionnaire.getQuaisDificuldadesCredito(),
                questionnaire == null ? null : questionnaire.getFezInvestimentoNegocio(),
                questionnaire == null ? null : questionnaire.getAcessoTecnologia(),
                questionnaire == null ? null : questionnaire.getUsaRedesSociais(),
                questionnaire == null ? null : questionnaire.getRedesSociaisUtilizadas(),
                questionnaire == null ? null : questionnaire.getParticipaAssociacao(),
                questionnaire == null ? null : questionnaire.getRecebeApoioFamiliaComunidade(),
                questionnaire == null ? null : questionnaire.getAcreditaRedeApoio(),
                questionnaire == null ? null : questionnaire.getPrincipaisDificuldades(),
                questionnaire == null ? null : questionnaire.getOportunidadesCrescimento(),
                questionnaire == null ? null : questionnaire.getExpectativasPrograma(),
                questionnaire == null ? null : questionnaire.getRendaOuQualidadeMelhorou(),
                questionnaire == null ? null : questionnaire.getGeraEmpregos(),
                questionnaire == null ? null : questionnaire.getSofreuPreconceitoGenero(),
                questionnaire == null ? null : questionnaire.getDivisaoTempoTarefasNegocio(),
                questionnaire == null ? null : questionnaire.getSentimentoAposProjeto(),
                questionnaire == null ? null : questionnaire.getAceiteLgpd()
        );
    }

    private SocioEconomicQuestionnaireResponseDTO toQuestionnaireResponse(SocioEconomicQuestionnaire questionnaire) {
        if (questionnaire == null) {
            return null;
        }

        return new SocioEconomicQuestionnaireResponseDTO(
                questionnaire.getId(),
                questionnaire.getEnrollment().getId(),
                questionnaire.getEstadoCivil(),
                questionnaire.getRacaCor(),
                questionnaire.getComunidadeTradicional(),
                questionnaire.getPossuiDeficiencia(),
                questionnaire.getQualDeficiencia(),
                questionnaire.getBairroMunicipio(),
                questionnaire.getQuantidadeFilhosDependentes(),
                questionnaire.getZonaResidencia(),
                questionnaire.getGrauEscolaridade(),
                questionnaire.getFezCursoCapacitacao(),
                questionnaire.getCursosCapacitacao(),
                questionnaire.getParticipouProgramaEmpreendedorismo(),
                questionnaire.getQualPrograma(),
                questionnaire.getRendaMensalIndividual(),
                questionnaire.getRendaMensalFamiliar(),
                questionnaire.getFontesRenda(),
                questionnaire.getTipoMoradia(),
                questionnaire.getAcessosCasa(),
                questionnaire.getAreaNegocio(),
                questionnaire.getTempoNegocio(),
                questionnaire.getNegocioFormalizado(),
                questionnaire.getQuantidadePessoasTrabalham(),
                questionnaire.getFaturamentoMensal(),
                questionnaire.getRecebeuApoioFinanceiro(),
                questionnaire.getDificuldadeCredito(),
                questionnaire.getQuaisDificuldadesCredito(),
                questionnaire.getFezInvestimentoNegocio(),
                questionnaire.getAcessoTecnologia(),
                questionnaire.getUsaRedesSociais(),
                questionnaire.getRedesSociaisUtilizadas(),
                questionnaire.getParticipaAssociacao(),
                questionnaire.getRecebeApoioFamiliaComunidade(),
                questionnaire.getAcreditaRedeApoio(),
                questionnaire.getPrincipaisDificuldades(),
                questionnaire.getOportunidadesCrescimento(),
                questionnaire.getExpectativasPrograma(),
                questionnaire.getRendaOuQualidadeMelhorou(),
                questionnaire.getGeraEmpregos(),
                questionnaire.getSofreuPreconceitoGenero(),
                questionnaire.getDivisaoTempoTarefasNegocio(),
                questionnaire.getSentimentoAposProjeto(),
                questionnaire.getAceiteLgpd(),
                questionnaire.getCreatedAt(),
                questionnaire.getUpdatedAt()
        );
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }

    private String toYesNo(Boolean value) {
        if (value == null) {
            return "";
        }

        return Boolean.TRUE.equals(value) ? "Sim" : "Nao";
    }

    private String decimalToString(java.math.BigDecimal value) {
        return value == null ? "" : value.toPlainString();
    }

    private String intToString(Integer value) {
        return value == null ? "" : value.toString();
    }
}
