# desafio-pleno-techne

Repositório do Desafio Pleno da Techne.

## Projetos

- **ms-backend** — API REST em **Java 21** com **Spring Boot**, **JPA** e **MySQL**. Expõe os endpoints de negócio (alunos, unidades de ensino, cursos, disciplinas, turmas e matrículas) e a documentação Swagger.
- **pg-front** — Interface web em **Angular 21** com **Angular Material** e **TypeScript**. Consome a API do backend e oferece as telas de gestão acadêmica.
- **db-flyway** — Migrations de banco com **Flyway** e **MySQL**. Cria o schema, tabelas e dados iniciais do sistema.

## Documentação

- [Arquitetura](docs/ARQUITETURA.md) — estrutura e integração dos três projetos, modelo de dados e casos de uso.

## Como iniciar localmente

### Pré-requisitos

- Docker (e Docker Compose)
- Java 21
- Node.js **20.19.0** (recomendado via [nvm](https://github.com/nvm-sh/nvm))

### Opção 1 — Stack completa com Docker

Na pasta raiz:

```bash
docker compose up -d
```

Para recriar os containers:

```bash
docker compose up -d --build --force-recreate
```

Sobe MySQL, aplica as migrations Flyway, o backend e o frontend.

### Opção 2 — Scripts locais (MySQL no Docker; API e front na máquina)

**Linux / macOS / WSL**

```bash
./start-local.sh
```

**Windows**

```bat
start-local.bat
```

O script sobe o MySQL (e aplica as migrations se necessário), inicia o backend e o frontend. Pressione `Ctrl+C` no terminal do script para encerrar backend e frontend.

### URLs

| Serviço   | Endereço                                                              |
|-----------|-----------------------------------------------------------------------|
| Frontend  | http://localhost:4200                                                 |
| Backend   | http://localhost:8060                                                 |
| Swagger   | http://localhost:8060/swagger-ui.html                                 |
| MySQL     | `localhost:3306` (banco `ms_backend`, user/senha `root`/`root`)       |

### Testes do backend

```bash
cd ms-backend
./mvnw test
```
