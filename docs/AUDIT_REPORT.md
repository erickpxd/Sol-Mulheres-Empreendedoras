# Auditoria do Backend SOL

Data da auditoria: 2026-06-14

Escopo analisado: seguranca, autenticacao/autorizacao, JWT, validacoes, banco de dados, queries, API, DTOs, tratamento de erros, exportacao Excel e organizacao de codigo. Esta auditoria nao altera regras de negocio.

## Resumo executivo

O backend esta funcionalmente bem encaminhado para o fluxo publico/privado atual: cursos, parceiros, depoimentos e home possuem acesso publico; rotas administrativas estao protegidas por `ADMIN`; inscricao e questionario exigem autenticacao; e a exportacao usa DTOs. Os maiores riscos para producao estao em hardening operacional e seguranca: segredo JWT com fallback, falta de protecao contra brute force, validacoes fracas em dados pessoais/socioeconomicos, exportacao Excel em memoria e ausencia de testes automatizados para autorizacao/ownership.

## Problemas criticos

### 1. Segredo JWT possui fallback utilizavel em producao

- Referencia: `backend/src/main/resources/application.yml:31-35`
- O valor `JWT_SECRET` tem fallback `change-me-in-production-change-me-in-production`.
- Se o servico subir em producao sem variavel de ambiente, todos os tokens serao assinados com um segredo previsivel.
- Recomendacao:
  - Remover fallback em perfil de producao.
  - Validar no startup que o segredo existe, tem tamanho minimo forte e nao corresponde a valores padrao.
  - Separar `application-dev.yml` de `application-prod.yml`.

### 2. Login e registro nao possuem protecao contra brute force/abuso

- Referencias: `backend/src/main/java/com/sol/service/AuthService.java:25-60`, `backend/src/main/java/com/sol/security/SecurityConfig.java:38`
- `/api/v1/auth/**` esta publico, como esperado, mas nao ha rate limiting, lockout temporario, captcha adaptativo, auditoria de falhas ou throttling por IP/email.
- Risco: ataques de credential stuffing, enumeracao indireta e consumo de recursos.
- Recomendacao:
  - Implementar rate limiting por IP e por email, preferencialmente em camada gateway/reverse proxy e tambem com protecao na aplicacao para login.
  - Registrar tentativas falhas com metadados minimos.
  - Considerar bloqueio temporario progressivo por email.

### 3. Exportacao Excel carrega todos os registros em memoria

- Referencias: `backend/src/main/java/com/sol/service/EnrollmentService.java:102-196`, `backend/src/main/java/com/sol/repository/EnrollmentRepository.java:64-83`
- A exportacao busca todos os registros filtrados em uma `List`, mapeia tudo para DTO e monta `XSSFWorkbook` em memoria.
- Risco: alto consumo de memoria, lentidao e possivel indisponibilidade do backend quando houver muitas inscricoes.
- Recomendacao:
  - Migrar para `SXSSFWorkbook` ou streaming.
  - Definir limite maximo por exportacao ou processar de forma assincrona.
  - Paginacao interna no processamento e escrita incremental.
  - Adicionar metricas/timeout para exportacoes grandes.

### 4. Falta cobertura automatizada nos fluxos de autorizacao e ownership

- Referencias principais: `backend/src/main/java/com/sol/security/SecurityConfig.java:32-58`, `backend/src/main/java/com/sol/service/EnrollmentService.java:63-85`
- O fluxo depende de regras sensiveis:
  - Visitante pode listar cursos.
  - CLIENT pode se inscrever.
  - CLIENT nao pode responder questionario de outra usuaria.
  - ADMIN acessa rotas administrativas.
  - Perfil empreendedor e obrigatorio antes do questionario.
- Sem testes, regressao em seguranca pode passar despercebida.
- Recomendacao:
  - Criar testes de integracao com Spring Security para endpoints publicos, autenticados e admin.
  - Cobrir duplicidade de inscricao, ownership do questionario, perfil obrigatorio e delete de curso com inscricoes.

## Melhorias recomendadas

### Seguranca e JWT

1. Exigir issuer na validacao do token.
   - Referencia: `backend/src/main/java/com/sol/security/JwtService.java:25-55`
   - O token e emitido com `issuer`, mas a validacao nao exige esse issuer no parser.
   - Recomendacao: validar issuer esperado e, se necessario, audience.

2. Definir estrategia de revogacao/rotacao de tokens.
   - Atualmente tokens continuam validos ate expirar, mesmo apos troca de role ou suspeita de vazamento.
   - Recomendacao: usar expiracao curta, refresh token, `jti` e blacklist/denylist quando houver logout ou comprometimento.

3. Normalizar email em cadastro e login.
   - Referencia: `backend/src/main/java/com/sol/service/AuthService.java:25-60`
   - Hoje email e usado como recebido. Espacos e variacoes de caixa podem gerar inconsistencias dependendo da collation do banco.
   - Recomendacao: aplicar `trim().toLowerCase()` antes de consultar/salvar e considerar indice unico funcional em `lower(email)`.

4. Tratar colisao de email por constraint do banco.
   - Referencia: `backend/src/main/java/com/sol/service/AuthService.java:25-36`
   - Existe verificacao previa `existsByEmail`, mas duas requisicoes concorrentes ainda podem chegar ao `save`.
   - Recomendacao: adicionar handler para `DataIntegrityViolationException` retornando `409 Conflict`.

5. Revisar exposicao do Swagger em producao.
   - Referencia: `backend/src/main/java/com/sol/security/SecurityConfig.java:33-37`
   - Swagger publico e util em desenvolvimento, mas pode expor superficie de API.
   - Recomendacao: manter publico em dev/homologacao e proteger/desabilitar em producao conforme politica do projeto.

6. Configurar CORS explicitamente.
   - Nao foi identificado bean/politica de CORS.
   - Recomendacao: liberar apenas origens conhecidas do frontend, metodos necessarios e headers de autorizacao.

### Validacoes

1. Fortalecer validacao de CPF, CNPJ, CEP e telefone.
   - Referencia: `backend/src/main/java/com/sol/dto/ParticipantProfileRequestDTO.java:23-83`
   - Hoje ha `@Size`, mas nao validacao de formato nem digitos verificadores para CPF/CNPJ.
   - Recomendacao: usar validators especificos ou constraints customizadas.

2. Exigir aceite LGPD como verdadeiro, nao apenas nao nulo.
   - Referencias:
     - `backend/src/main/java/com/sol/dto/ParticipantProfileRequestDTO.java:81-83`
     - `backend/src/main/java/com/sol/dto/SocioEconomicQuestionnaireRequestDTO.java:158-160`
   - `false` passa pela validacao atual.
   - Recomendacao: usar `@AssertTrue` para consentimentos obrigatorios.

3. Validar numeros nao negativos.
   - Referencia: `backend/src/main/java/com/sol/dto/SocioEconomicQuestionnaireRequestDTO.java:34-92`
   - Campos como quantidade de filhos, pessoas trabalhando, rendas e faturamento nao possuem `@Min(0)` ou `@PositiveOrZero`.
   - Recomendacao: aplicar constraints para evitar dados invalidos.

4. Revisar consistencia entre idade e data de nascimento.
   - Referencia: `backend/src/main/java/com/sol/dto/ParticipantProfileRequestDTO.java:33-39`
   - Idade e enviada pelo cliente e pode divergir da data de nascimento.
   - Recomendacao: calcular no backend ou validar coerencia.

### Banco de dados e desempenho

1. Adicionar indices para filtros e relacionamentos mais usados.
   - Referencias:
     - `backend/src/main/resources/db/migration/V1__create_initial_schema.sql:23-33`
     - `backend/src/main/resources/db/migration/V2__add_participant_profile_and_questionnaire.sql:33-83`
     - `backend/src/main/java/com/sol/repository/EnrollmentRepository.java:28-83`
   - Recomendados:
     - `enrollments(user_id)`
     - `enrollments(course_id)`
     - `enrollments(status)`
     - `enrollments(data_inscricao)`
     - `enrollments(course_id, status, data_inscricao)`
     - `socio_economic_questionnaires(enrollment_id)` ja e unico, mas confirmar indice gerado pelo banco.
   - Para busca textual por curso/usuaria, considerar indices funcionais ou trigram.

2. Otimizar busca por titulo.
   - Referencia: `backend/src/main/java/com/sol/repository/CourseRepository.java`
   - `ContainingIgnoreCase` geralmente vira `LIKE %termo%`, que nao escala bem sem indice apropriado.
   - Recomendacao: usar `pg_trgm` com GIN ou busca full-text se a landing crescer.

3. Limitar tamanho maximo de pagina.
   - Referencias:
     - `backend/src/main/java/com/sol/controller/CourseController.java`
     - `backend/src/main/java/com/sol/controller/PartnerController.java`
     - `backend/src/main/java/com/sol/controller/TestimonialController.java`
     - `backend/src/main/java/com/sol/controller/AdminEnrollmentController.java`
   - Controllers recebem `Pageable` diretamente sem limite maximo centralizado.
   - Recomendacao: configurar `spring.data.web.pageable.max-page-size` ou sanitizar pageable.

4. Revisar tipos de data/hora.
   - Referencias: migrations usam `TIMESTAMP`; entidades usam `LocalDateTime`.
   - Recomendacao: em producao, preferir `Instant`/`OffsetDateTime` com `TIMESTAMPTZ` para eventos/auditoria.

5. Revisar `baseline-on-migrate`.
   - Referencia: `backend/src/main/resources/application.yml:21-24`
   - `baseline-on-migrate: true` pode mascarar banco existente sem historico correto de Flyway.
   - Recomendacao: habilitar apenas quando necessario e controlar por perfil/ambiente.

### API e erros

1. Padronizar erros tambem para falhas comuns fora de validacao Bean Validation.
   - Referencia: `backend/src/main/java/com/sol/exception/GlobalExceptionHandler.java:19-85`
   - Faltam handlers especificos para:
     - `DataIntegrityViolationException`
     - `MethodArgumentTypeMismatchException` ou enum invalido em query param
     - `HttpMessageNotReadableException` para JSON malformado
   - Recomendacao: retornar sempre `ApiError` com status adequado.

2. Logar excecoes inesperadas.
   - Referencia: `backend/src/main/java/com/sol/exception/GlobalExceptionHandler.java:77-84`
   - O handler retorna mensagem generica, correto para cliente, mas nao registra stacktrace.
   - Recomendacao: adicionar logger com correlation/request id.

3. Padronizar 401/403 do Spring Security no formato da API.
   - Autenticacao ausente/invalida pode nao passar pelo `GlobalExceptionHandler`.
   - Recomendacao: configurar `AuthenticationEntryPoint` e `AccessDeniedHandler` customizados retornando `ApiError`.

4. Revisar idioma e nomenclatura dos DTOs publicos.
   - Ha mistura de nomes em ingles e portugues em algumas respostas, por exemplo listas `courses/partners/metrics` e campos em portugues.
   - Recomendacao: escolher convencao unica para API publica.

5. Definir comportamento de perfil inexistente.
   - `GET /api/v1/users/me/participant-profile` retornar `404` e aceitavel, mas frontend pode se beneficiar de `204 No Content` ou campo `participantProfile: null` em `/me`.
   - Recomendacao: documentar claramente e manter consistente.

### Codigo e manutencao

1. Extrair exportacao Excel de `EnrollmentService`.
   - Referencia: `backend/src/main/java/com/sol/service/EnrollmentService.java:102-196`
   - A classe mistura regra de inscricao, mapeamento e geracao de arquivo.
   - Recomendacao: criar `EnrollmentExportService` ou `EnrollmentExcelExporter`.

2. Extrair mapeamentos para classes dedicadas.
   - Referencia: `backend/src/main/java/com/sol/service/EnrollmentService.java:199-260` e demais services.
   - Ha mapeamento manual extenso em services.
   - Recomendacao: usar mappers locais ou MapStruct, mantendo DTOs fora das entidades.

3. Reduzir duplicacao de regras de admin.
   - Referencias: `SecurityConfig` e controllers com `@PreAuthorize`.
   - Hoje a protecao esta redundante de forma positiva, mas pode haver drift conforme novos endpoints surgirem.
   - Recomendacao: manter uma estrategia consistente: path-based no `SecurityConfig` e/ou method security como padrao documentado.

4. Remover DTOs/classes nao usados quando estabilizar o dominio.
   - Exemplo a verificar: DTOs antigos de enrollment/request e mappers genericos remanescentes.
   - Recomendacao: rodar analise estatica antes de fechar release.

## Melhorias opcionais

1. Adicionar Actuator com health/readiness/liveness.
   - Util para deploy, observabilidade e orquestradores.

2. Criar perfis `dev`, `test` e `prod`.
   - Separar Swagger, logs SQL, Flyway baseline, CORS e secrets por ambiente.

3. Adicionar auditoria de acoes administrativas.
   - Registrar criacao/edicao/delecao de cursos, parceiros, depoimentos e exportacoes.

4. Adicionar `@Version` para controle otimista.
   - Evita perda silenciosa de atualizacoes concorrentes em CRUD administrativo.

5. Considerar soft delete/publication status para cursos.
   - Em producao, remover curso pode conflitar com historico e relatorios. Um status `DRAFT/PUBLISHED/ARCHIVED` pode ser mais seguro.

6. Melhorar observabilidade.
   - Logs estruturados, request id/correlation id, metricas de latencia por endpoint, metricas de exportacao e contadores de falha de login.

7. Revisar politica de retencao de dados pessoais.
   - O sistema armazena CPF, CNPJ, telefone e dados socioeconomicos. Definir retencao, base legal, exclusao/anonymizacao e acesso administrativo minimo.

8. Criar pipeline de qualidade.
   - Checkstyle/Spotless, SpotBugs, OWASP Dependency Check, testes e build em CI.

## Checklist sugerido antes de producao

- [ ] Remover fallback de segredo JWT em producao.
- [ ] Implementar rate limiting para `/api/v1/auth/login` e `/api/v1/auth/register`.
- [ ] Criar testes de seguranca para public/client/admin.
- [ ] Adicionar indices de enrollment e buscas principais.
- [ ] Limitar page size maximo.
- [ ] Migrar exportacao Excel para streaming ou processo assincrono.
- [ ] Fortalecer validacoes de CPF/CNPJ/CEP/telefone/LGPD/numericos.
- [ ] Padronizar handlers de erro e respostas 401/403.
- [ ] Configurar CORS por ambiente.
- [ ] Revisar Swagger aberto em producao.
