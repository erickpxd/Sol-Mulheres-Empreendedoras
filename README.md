# 🌟 Plataforma Empreendedora Sol

> Plataforma web para divulgação, gestão de cursos presenciais e monitoramento de impacto social voltada ao empreendedorismo feminino.

---

## 📋 Sobre o Projeto

A **Plataforma Empreendedora Sol** é um sistema web desenvolvido para centralizar a divulgação e o gerenciamento de cursos presenciais voltados a mulheres empreendedoras.

A plataforma atende dois perfis principais:

- **Participantes** — visualizam cursos disponíveis, criam conta e realizam inscrições online.
- **Administradores** — gerenciam cursos, inscrições, controle de presença e acompanham indicadores sociais e operacionais via dashboard.

---

## 🚀 Funcionalidades

### Área Pública
- Página institucional com cursos em destaque e indicadores do projeto
- Listagem de cursos com filtros
- Detalhes do curso (título, descrição, local, data, horário, vagas)
- Cadastro de participante e inscrição online

### Área Administrativa
- CRUD completo de cursos (criar, editar, publicar, cancelar)
- Controle de vagas e lista de espera
- Gestão de participantes e dados socioeconômicos
- Aprovação e acompanhamento de inscrições
- Registro de presença e histórico de participação
- Dashboard com indicadores: total de participantes, inscrições por curso, presença, escolaridade, renda, segmentos de negócio e bairros atendidos

---

## 🛠️ Stack Tecnológica

### Frontend
| Tecnologia | Descrição |
|---|---|
| [Next.js](https://nextjs.org/) | Framework React com SSR e roteamento |
| [React](https://react.dev/) | Biblioteca de interface |
| [Tailwind CSS](https://tailwindcss.com/) | Estilização utilitária |

### Backend
| Tecnologia | Descrição |
|---|---|
| [Java](https://www.java.com/) | Linguagem principal |
| [Spring Boot](https://spring.io/projects/spring-boot) | Framework para APIs REST |
| [Spring Security](https://spring.io/projects/spring-security) | Autenticação e autorização |

### Banco de Dados
| Tecnologia | Descrição |
|---|---|
| [PostgreSQL](https://www.postgresql.org/) | Banco de dados relacional |

### Documentação & Infra
| Tecnologia | Descrição |
|---|---|
| [Swagger / OpenAPI](https://swagger.io/) | Documentação da API |
| Git Flow | Estratégia de branching |

---

## 🗂️ Estrutura do Banco de Dados

Principais entidades:

```
usuarios
participantes
  ├── enderecos
  ├── negocios
  └── perfil_socioeconomico
cursos
inscricoes
presenca
```

---

## 🔑 Requisitos Funcionais

| Código | Requisito |
|---|---|
| RF01 | Cadastro de participantes |
| RF02 | Login de usuários |
| RF03 | Listagem de cursos disponíveis |
| RF04 | Inscrição em cursos |
| RF05 | Gerenciamento de cursos |
| RF06 | Controle de vagas |
| RF07 | Registro de presença |
| RF08 | Dashboards administrativos |
| RF09 | Armazenamento de dados socioeconômicos |
| RF10 | Gerenciamento de inscrições |

---

## ⚙️ Requisitos Não Funcionais

| Código | Requisito |
|---|---|
| RNF01 | Interface responsiva |
| RNF02 | Compatível com dispositivos móveis |
| RNF03 | Autenticação segura |
| RNF04 | Conformidade com a LGPD |
| RNF05 | Boa usabilidade |
| RNF06 | Arquitetura escalável |
| RNF07 | API documentada |

---

## 🔄 Fluxo Principal

```
Usuária acessa a plataforma
        ↓
Visualiza cursos disponíveis
        ↓
Seleciona um curso
        ↓
Realiza cadastro / login
        ↓
Efetua inscrição
        ↓
Admin acompanha inscrições
        ↓
Curso presencial acontece
        ↓
Admin registra presença
        ↓
Dashboard atualiza indicadores
```

---

## 📅 Roadmap de Desenvolvimento

O projeto segue metodologia ágil com entregas semanais:

| Semana | Foco | Entregas |
|---|---|---|
| 1 | Descoberta e organização | BRD, fluxos, wireframes, banco, backlog, arquitetura, definição visual, MVP |
| 2 | Base do projeto | Auth, banco, entidades, setup Next.js, layout base, deploy dev, Git Flow, Swagger |
| 3 | Cursos e inscrições | Listagem, detalhes, formulário de inscrição, CRUD cursos, controle de vagas |
| 4 | Admin e dashboards | Gestão de participantes/inscrições, controle de presença, dashboard completo |
| 5 | Refinamento e deploy | Responsividade, UX, LGPD, testes, deploy final, documentação |

---

## ▶️ Como Executar Localmente

### Pré-requisitos

- Java 17+
- Node.js 18+
- PostgreSQL 15+

### Backend

```bash
# Clone o repositório
git clone https://github.com/apontiacademy/pime-pe-bfd26re.git

# Acesse a pasta do backend
cd backend

# Configure as variáveis de ambiente
cp .env.example .env

# Execute a aplicação
./mvnw spring-boot:run
```

### Frontend

```bash
# Acesse a pasta do frontend
cd frontend

# Instale as dependências
npm install

# Inicie em modo de desenvolvimento
npm run dev
```

A aplicação estará disponível em `http://localhost:3000` e a API em `http://localhost:8080`.

A documentação Swagger estará acessível em `http://localhost:8080/swagger-ui.html`.

---

## 🤝 Contribuição

Contribuições são bem-vindas!

```bash
# 1. Faça um fork do projeto
# 2. Crie sua branch
git checkout -b feature/nova-funcionalidade

# 3. Commit suas alterações
git commit -m "feat: descrição da funcionalidade"

# 4. Envie para a branch
git push origin feature/nova-funcionalidade

# 5. Abra um Pull Request
```

> Por favor, siga o padrão de commits [Conventional Commits](https://www.conventionalcommits.org/pt-br/) e garanta que os testes estejam passando antes de abrir o PR.

---

## 📚 Referências

ASSOCIAÇÃO BRASILEIRA DE NORMAS TÉCNICAS. **ABNT NBR 6023:2018**: Informação e documentação — Referências — Elaboração. Rio de Janeiro: ABNT, 2018.

ASSOCIAÇÃO BRASILEIRA DE NORMAS TÉCNICAS. **ABNT NBR 14724:2011**: Informação e documentação — Trabalhos acadêmicos — Apresentação. Rio de Janeiro: ABNT, 2011.

---

## 📄 Licença

Este projeto está sob a licença MIT. Sinta-se livre para usar e adaptar conforme necessário.

---

<p align="center">Feito com 💛 para o empreendedorismo feminino</p>