# SOL Backend

Backend da plataforma SOL - Rede de Mulheres Empreendedoras.

## Objetivo

A SOL oferece cursos gratuitos para mulheres empreendedoras. Este backend expoe APIs para:

- consulta publica de cursos, parceiros, depoimentos e home;
- cadastro e login de usuarias;
- inscricao em cursos;
- preenchimento do questionario socioeconomico por inscricao;
- gestao administrativa de cursos, parceiros, depoimentos, inscricoes e dashboard.

## Tecnologias

- Java 21
- Spring Boot 3
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL
- Flyway
- Lombok
- Maven
- Bean Validation
- OpenAPI/Swagger
- Apache POI para exportacao Excel

## Fluxo de Inscricao

O fluxo de inscricao acontece em duas etapas:

1. A visitante visualiza cursos publicamente.
2. A visitante cria uma conta e faz login.
3. A usuaria autenticada se inscreve em um curso. A inscricao nasce com status `PENDING_QUESTIONNAIRE`.
4. A usuaria preenche o `ParticipantProfile`, que representa a primeira etapa do cadastro da empreendedora.
5. A usuaria responde o questionario socioeconomico vinculado a inscricao daquele curso.
6. A inscricao muda para `COMPLETED`.

Uma usuaria pode responder questionarios diferentes para cursos diferentes. O questionario socioeconomico fica vinculado a `Enrollment`, nao diretamente a `User`.

## Como Rodar Localmente

### Com Docker

Na raiz do repositório:

```bash
cp .env.example .env
docker compose up --build
```

A API sobe em:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

Comandos úteis:

```bash
docker compose up --build -d
docker compose logs -f backend
docker compose down
docker compose down -v
```

### Sem Docker

Entre na pasta do backend:

```bash
cd backend
```

Ative o JDK local baixado para o projeto:

```bash
source scripts/use-local-java.sh
```

Execute a aplicacao:

```bash
./mvnw spring-boot:run
```

A API sobe em:

```text
http://localhost:8080
```

## Como Rodar os Testes

Os testes atuais são unitários e não precisam do PostgreSQL rodando.

### Sem Docker

Use esta opção quando você já estiver com o Java local configurado e quiser feedback rápido.

Entre na pasta do backend:

```bash
cd backend
```

Ative o JDK local do projeto:

```bash
source scripts/use-local-java.sh
```

Rode a suíte de testes:

```bash
./mvnw test
```

Para rodar testes, gerar o pacote `.jar` e validar cobertura com JaCoCo:

```bash
./mvnw verify
```

### Com Docker

Use esta opção quando quiser testar em um ambiente limpo, sem depender do Java instalado na máquina.

Na raiz do repositório:

```bash
docker build --target test -t sol-backend-test ./backend
```

O comando acima usa o estágio `test` do `Dockerfile`. Se algum teste falhar, o build falha.

Se seu usuário não tiver permissão para acessar o Docker, rode com `sudo`:

```bash
sudo docker build --target test -t sol-backend-test ./backend
```

### Qual comando usar?

- `./mvnw test`: mais rápido para desenvolvimento local.
- `./mvnw verify`: melhor antes de entregar, porque também valida cobertura.
- `docker build --target test ...`: melhor para confirmar que os testes passam em ambiente limpo.

## Variaveis de Ambiente

Valores padrao estao em `src/main/resources/application.yml`.

```bash
export DATABASE_URL="jdbc:postgresql://localhost:5432/sol"
export DATABASE_USERNAME="postgres"
export DATABASE_PASSWORD="postgres"
export JWT_SECRET="change-me-in-production-change-me-in-production"
export JWT_ISSUER="sol-backend"
export JWT_EXPIRATION_MINUTES="120"
export SERVER_PORT="8080"
```

Observacao: `JWT_SECRET` precisa ter tamanho suficiente para HMAC-SHA.

## Swagger

Com a aplicacao rodando:

```text
http://localhost:8080/swagger-ui.html
```

O Swagger esta configurado com Bearer JWT. Depois do login, use o botao `Authorize` e informe:

```text
Bearer {token}
```

## Principais Endpoints

Publicos:

- `GET /api/v1/home`
- `GET /api/v1/courses`
- `GET /api/v1/courses/{id}`
- `GET /api/v1/partners`
- `GET /api/v1/testimonials`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

Autenticados `CLIENT` ou `ADMIN`:

- `GET /api/v1/users/me`
- `GET /api/v1/users/me/participant-profile`
- `POST /api/v1/users/me/participant-profile`
- `PUT /api/v1/users/me/participant-profile`
- `POST /api/v1/courses/{courseId}/enroll`
- `POST /api/v1/enrollments/{enrollmentId}/questionnaire`

Administrativos `ADMIN`:

- `GET /api/v1/admin/dashboard`
- `POST /api/v1/admin/courses`
- `PUT /api/v1/admin/courses/{id}`
- `DELETE /api/v1/admin/courses/{id}`
- `POST /api/v1/admin/partners`
- `PUT /api/v1/admin/partners/{id}`
- `DELETE /api/v1/admin/partners/{id}`
- `POST /api/v1/admin/testimonials`
- `PUT /api/v1/admin/testimonials/{id}`
- `DELETE /api/v1/admin/testimonials/{id}`
- `GET /api/v1/admin/enrollments`
- `GET /api/v1/admin/courses/{courseId}/enrollments`
- `GET /api/v1/admin/courses/{courseId}/enrollments/export`

## Build

```bash
JAVA_HOME="$PWD/.tools/java" PATH="$PWD/.tools/java/bin:$PATH" ./mvnw clean install
```

## Teste Rapido do Fluxo

Registrar usuaria:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva",
    "email": "maria@exemplo.com",
    "senha": "SenhaForte123"
  }'
```

Login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "maria@exemplo.com",
    "senha": "SenhaForte123"
  }'
```

Guarde o `accessToken` retornado:

```bash
export TOKEN="cole-o-token-aqui"
```

Criar primeira etapa do cadastro:

```bash
curl -X POST http://localhost:8080/api/v1/users/me/participant-profile \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nomeCompleto": "Maria Silva Santos",
    "email": "maria@exemplo.com",
    "telefone": "81999990000",
    "cpf": "12345678901",
    "dataNascimento": "1990-05-20",
    "idade": 36,
    "rua": "Rua das Flores, 100",
    "bairro": "Boa Vista",
    "cidade": "Recife",
    "cep": "50000000",
    "nivelEscolaridade": "Ensino medio completo",
    "nomeEmpresa": "Doces da Maria",
    "cnpj": "12345678000190",
    "segmento": "Alimentacao",
    "produtosOuServicos": "Bolos e doces",
    "aceiteLgpd": true
  }'
```

Inscrever em curso:

```bash
curl -X POST http://localhost:8080/api/v1/courses/{courseId}/enroll \
  -H "Authorization: Bearer $TOKEN"
```

Responder questionario:

```bash
curl -X POST http://localhost:8080/api/v1/enrollments/{enrollmentId}/questionnaire \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "estadoCivil": "Solteira",
    "racaCor": "Parda",
    "comunidadeTradicional": "Nao se aplica",
    "possuiDeficiencia": false,
    "qualDeficiencia": "",
    "bairroMunicipio": "Boa Vista, Recife",
    "quantidadeFilhosDependentes": 2,
    "zonaResidencia": "Urbana",
    "grauEscolaridade": "Ensino medio completo",
    "fezCursoCapacitacao": true,
    "cursosCapacitacao": "Curso de vendas online",
    "participouProgramaEmpreendedorismo": false,
    "qualPrograma": "",
    "rendaMensalIndividual": 1500.00,
    "rendaMensalFamiliar": 3200.00,
    "fontesRenda": "Vendas do negocio",
    "tipoMoradia": "Propria",
    "acessosCasa": "Internet, agua, energia",
    "areaNegocio": "Alimentacao",
    "tempoNegocio": "1 a 3 anos",
    "negocioFormalizado": false,
    "quantidadePessoasTrabalham": 1,
    "faturamentoMensal": 2500.00,
    "recebeuApoioFinanceiro": false,
    "dificuldadeCredito": true,
    "quaisDificuldadesCredito": "Falta de garantias",
    "fezInvestimentoNegocio": true,
    "acessoTecnologia": "Usa celular e redes sociais",
    "usaRedesSociais": true,
    "redesSociaisUtilizadas": "Instagram, WhatsApp",
    "participaAssociacao": false,
    "recebeApoioFamiliaComunidade": true,
    "acreditaRedeApoio": true,
    "principaisDificuldades": "Acesso a credito e divulgacao",
    "oportunidadesCrescimento": "Formalizar e aumentar vendas",
    "expectativasPrograma": "Aprender gestao financeira",
    "rendaOuQualidadeMelhorou": false,
    "geraEmpregos": false,
    "sofreuPreconceitoGenero": true,
    "divisaoTempoTarefasNegocio": "Divide tempo entre casa e producao",
    "sentimentoAposProjeto": "Mais confiante",
    "aceiteLgpd": true
  }'
```

## Permissoes

- `CLIENT`: papel padrao criado no registro publico. Pode consultar seus dados, criar/editar o proprio perfil, inscrever-se em cursos e responder o proprio questionario.
- `ADMIN`: pode acessar endpoints `/api/v1/admin/**`, gerenciar cursos, parceiros, depoimentos, consultar dashboard, listar inscricoes e exportar Excel.

Contas `ADMIN` nao devem ser criadas pelo endpoint publico de registro.
