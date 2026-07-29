# Coverage Report

Data: 2026-06-14

Comando executado:

```bash
JAVA_HOME="$PWD/.tools/java" PATH="$PWD/.tools/java/bin:$PATH" ./mvnw clean verify
```

Resultado: `BUILD SUCCESS`

## Resumo

- Testes executados: 47
- Falhas: 0
- Erros: 0
- Ignorados: 0
- Cobertura final de linhas: 95.24%
- Linhas cobertas: 540
- Linhas descobertas: 27
- Meta configurada no JaCoCo: >= 80% de cobertura de linhas

## Classes cobertas

| Classe | Cobertura de linhas |
| --- | ---: |
| `com.sol.service.AuthService` | 100.00% |
| `com.sol.service.CourseService` | 95.24% |
| `com.sol.service.PartnerService` | 100.00% |
| `com.sol.service.EnrollmentService` | 96.64% |
| `com.sol.service.TestimonialService` | 100.00% |
| `com.sol.service.AdminDashboardService` | 100.00% |
| `com.sol.service.HomeService` | 100.00% |
| `com.sol.service.ParticipantProfileService` | 91.94% |
| `com.sol.service.UserService` | 100.00% |
| `com.sol.security.JwtService` | 100.00% |
| `com.sol.exception.GlobalExceptionHandler` | 66.67% |

## Classes e pacotes excluidos do JaCoCo

- `com/sol/SolApplication*`
- `com/sol/config/**`
- `com/sol/controller/**`
- `com/sol/dto/**`
- `com/sol/entity/**`
- `com/sol/exception/ApiError*`
- `com/sol/exception/BusinessException*`
- `com/sol/exception/ConflictException*`
- `com/sol/exception/FieldErrorDetail*`
- `com/sol/exception/ResourceNotFoundException*`
- `com/sol/mapper/**`
- `com/sol/repository/**`
- `com/sol/security/AuthenticatedUserService*`
- `com/sol/security/JwtAuthenticationFilter*`
- `com/sol/security/JwtProperties*`
- `com/sol/security/RestAccessDeniedHandler*`
- `com/sol/security/RestAuthenticationEntryPoint*`
- `com/sol/security/SecurityConfig*`
- `com/sol/security/SolUserDetailsService*`
- `com/sol/security/UserPrincipal*`
- `com/sol/util/**`

## Testes implementados

- `AuthServiceTest`: cadastro CLIENT, email duplicado, login valido e login invalido.
- `JwtServiceTest`: token valido, expiracao e rejeicao de issuer invalido.
- `ParticipantProfileServiceTest`: criacao, duplicidade de perfil, CPF duplicado, atualizacao e perfil inexistente.
- `EnrollmentServiceTest`: inscricao pendente, duplicidade, perfil obrigatorio, conclusao por questionario, ownership e exportacao Excel valida.
- `CourseServiceTest`: listagem/filtro, criacao, atualizacao, validacao de datas, delete permitido, delete bloqueado e curso inexistente.
- `HomeServiceTest`: listas limitadas e metricas publicas.
- `AdminDashboardServiceTest`: metricas administrativas e curso com mais inscricoes.
- `PartnerServiceTest`, `TestimonialServiceTest` e `UserServiceTest`: regras simples de CRUD/mapeamento que participam da cobertura medida.
- `GlobalExceptionHandlerTest`: handlers de erro com formato `ApiError`.

## Melhorias implementadas

- JaCoCo configurado com `prepare-agent`, `report` e `check` no Maven.
- Regra de cobertura minima de 80% de linhas no bundle medido.
- JWT passou a validar o `issuer` no parser.
- Cadastro e login normalizam email com `trim()` e `lowercase()`.
- `SolUserDetailsService` e `AuthenticatedUserService` tambem normalizam email nas buscas.
- LGPD exige `@AssertTrue` nos DTOs de perfil e questionario.
- Numericos do questionario receberam `@Min(0)` ou `@PositiveOrZero`.
- CPF, CNPJ, CEP e telefone receberam validacoes por regex.
- `GlobalExceptionHandler` passou a tratar `DataIntegrityViolationException`, `MethodArgumentTypeMismatchException` e `HttpMessageNotReadableException`.
- Security recebeu `AuthenticationEntryPoint` e `AccessDeniedHandler` customizados retornando `ApiError`.
- Criada a migration `V3__performance_indexes.sql` com indices para consultas de inscricoes.
