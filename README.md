# Plataforma Empreendedora SOL

Backend da plataforma SOL, uma API para divulgacao de cursos, inscricao de mulheres empreendedoras, questionario socioeconomico e gestao administrativa.

Este checkout contem o backend Spring Boot, migrations Flyway, Docker Compose com PostgreSQL e uma collection Postman automatizada para validar o fluxo principal.

## Stack

- Java 21
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- PostgreSQL 15
- Flyway
- Swagger / OpenAPI
- Docker / Docker Compose
- Postman / Newman

## Rodar com Docker

Pre-requisitos:

- Docker
- Docker Compose

Na raiz do projeto:

```bash
cp .env.example .env
sudo docker compose up --build -d
```

Se seu usuario tiver permissao para acessar o Docker sem `sudo`, pode rodar:

```bash
docker compose up --build -d
```

Servicos:

| Servico | URL / porta | Observacao |
|---|---:|---|
| API | `http://localhost:8080` | Backend Spring Boot |
| Swagger | `http://localhost:8080/swagger-ui.html` | Documentacao interativa |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` | Especificacao da API |
| PostgreSQL Docker | `localhost:5433` | Porta externa para DBeaver/pgAdmin |
| PostgreSQL interno | `db:5432` | Usado pelo backend dentro do Docker |

Credenciais padrao do banco Docker:

```text
Database: sol
User: postgres
Password: postgres
Porta local: 5433
```

Comandos uteis:

```bash
# Ver containers
sudo docker compose ps

# Ver logs da API
sudo docker compose logs -f backend

# Rebuild e subida em segundo plano
sudo docker compose up --build -d

# Parar os containers
sudo docker compose down

# Parar e apagar o volume do banco
sudo docker compose down -v
```

## Testar a API

### Swagger

Abra:

```text
http://localhost:8080/swagger-ui.html
```

Depois de fazer login, use o botao `Authorize` no Swagger e informe:

```text
Bearer {accessToken}
```

### Postman Automatizado

Os arquivos ficam em [docs/postman](docs/postman):

- [Collection automatizada](docs/postman/SOL_API_Automated.postman_collection.json)
- [Environment local Docker](docs/postman/SOL_API_Automated.postman_environment.json)
- [Guia do Postman](docs/postman/README.md)

No Postman:

1. Importe a collection.
2. Importe o environment.
3. Selecione `SOL API - Local Docker`.
4. Rode a collection desde `00 - Reset automated data`.

Via Newman:

```bash
newman run docs/postman/SOL_API_Automated.postman_collection.json \
  -e docs/postman/SOL_API_Automated.postman_environment.json
```

## Admin de Desenvolvimento

As migrations criam/corrigem um usuario admin para testes locais:

```text
Email: admin@sol.test
Senha: password123
```

Esse usuario deve ser usado apenas no ambiente local de desenvolvimento.

## Endpoints Principais

Publicos:

- `GET /api/v1/home`
- `GET /api/v1/courses`
- `GET /api/v1/courses/{id}`
- `GET /api/v1/partners`
- `GET /api/v1/testimonials`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

Autenticados:

- `GET /api/v1/users/me`
- `POST /api/v1/users/me/participant-profile`
- `PUT /api/v1/users/me/participant-profile`
- `POST /api/v1/courses/{courseId}/enroll`
- `POST /api/v1/enrollments/{enrollmentId}/questionnaire`

Admin:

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

## Documentacao Detalhada

- [Backend](backend/README.md): arquitetura do backend, fluxo de inscricao, variaveis, testes e endpoints.
- [Postman](docs/postman/README.md): como importar e rodar a collection automatizada.
- [Relatorio de cobertura](docs/COVERAGE_REPORT.md)
- [Relatorio de auditoria](docs/AUDIT_REPORT.md)

## Rodar Testes do Backend

Em ambiente limpo via Docker:

```bash
sudo docker build --target test -t sol-backend-test ./backend
```

Sem Docker, com Java 21 configurado:

```bash
cd backend
./mvnw test
```

## Estrutura

```text
.
├── backend/                 # API Spring Boot
├── docs/
│   └── postman/             # Collection e environment do Postman
├── docker-compose.yml       # API + PostgreSQL
└── .env.example             # Variaveis locais de exemplo
```

## Licenca

Este projeto esta sob a licenca MIT.
