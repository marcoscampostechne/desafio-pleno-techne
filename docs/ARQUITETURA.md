# Arquitetura — Desafio Pleno Techne

Documento técnico de arquitetura do sistema de gestão acadêmica. Descreve a estrutura dos três projetos que compõem a solução, o relacionamento entre eles, o modelo de dados e os casos de uso separados por módulo funcional.

> Para instruções de execução local, consulte o [README](../README.md) da raiz.

## Sumário

1. [Visão geral da solução](#1-visão-geral-da-solução)
2. [Estrutura dos três projetos](#2-estrutura-dos-três-projetos)
3. [Como os projetos se relacionam](#3-como-os-projetos-se-relacionam)
4. [Modelo de dados](#4-modelo-de-dados)
5. [Casos de uso](#5-casos-de-uso)
6. [Fluxos principais](#6-fluxos-principais)

---

## 1. Visão geral da solução

A solução é composta por três projetos independentes, versionados no mesmo repositório (monorepo), que se integram em tempo de execução via HTTP e via banco de dados compartilhado.

| Projeto | Responsabilidade | Stack | Porta |
|---|---|---|---|
| `db-flyway` | Versionamento do schema e carga inicial de dados | Flyway 11.8.1, MySQL 8.4 | — |
| `ms-backend` | API REST com as regras de negócio | Java 21, Spring Boot 4.1.0, JPA/Hibernate | `8060` |
| `pg-front` | Interface web de matrícula e coordenação | Angular 21, Angular Material, TypeScript 5.9 | `4200` |

### Topologia de execução

```mermaid
flowchart TB
    subgraph browser["Navegador"]
        SPA["SPA Angular<br/>pg-front"]
    end

    subgraph docker["Docker Compose — rede desafio-pleno"]
        NGINX["nginx<br/>container pg-front<br/>:80 → host :4200"]
        API["Spring Boot<br/>container ms-backend<br/>:8060"]
        MIG["Flyway CLI<br/>container db-flyway-migrate<br/>execução única"]
        DB[("MySQL 8.4<br/>container db-flyway-mysql<br/>:3306<br/>schema ms_backend")]
    end

    SPA -->|"HTTP / JSON"| NGINX
    NGINX -->|"proxy_pass<br/>/alunos, /cursos, /turmas,<br/>/disciplinas, /matriculas,<br/>/unidades-ensino"| API
    API -->|"JDBC<br/>mysql-connector-j"| DB
    MIG -->|"aplica migrations<br/>antes do boot da API"| DB
```

A ordem de inicialização é garantida pelo `docker-compose.yml`: o MySQL precisa estar *healthy*, o container de migrations precisa terminar com sucesso (`service_completed_successfully`) e só então o `ms-backend` sobe. O `pg-front` depende do `ms-backend`.

---

## 2. Estrutura dos três projetos

### 2.1 `db-flyway` — versionamento do banco

Projeto Maven cuja única função é hospedar os scripts SQL versionados. Não gera artefato executável em produção: no Docker Compose, os scripts são montados como volume dentro da imagem oficial do Flyway CLI.

```
db-flyway/
├── pom.xml
├── docker-compose.yml          # sobe MySQL + Flyway isoladamente
├── migrate.sh / migrate.bat    # aplica migrations manualmente
└── src/main/resources/db/migration/
    ├── V1__CREATE_T_ALUNO.sql
    ├── V1.1__TRIGGER_REG_ACADEMICO.sql
    ├── V1.2__INSERT_T_ALUNO.sql
    ├── V2__CREATE_T_UNIDADE_ENSINO.sql
    ├── V2.1__CREATE_T_CURSO.sql
    ├── V2.2__CREATE_T_DISCIPLINA.sql
    ├── V2.3__CREATE_T_TURMA.sql
    ├── V2.4__INSERT_T_UNIDADE_ENSINO.sql
    ├── V2.5__INSERT_T_CURSO.sql
    ├── V2.6__INSERT_T_DISCIPLINA.sql
    ├── V2.7__INSERT_T_TURMA.sql
    ├── V2.8__CREATE_T_MATRICULA.sql
    └── V2.9__INSERT_CURSOS_TURMAS_TESTE.sql
```

A convenção de nomes segue o padrão Flyway `V<versão>__<DESCRIÇÃO>.sql`. Migrations de estrutura (`CREATE`) e de carga (`INSERT`) são intercaladas por versão, de forma que a série `V1.x` monta o cadastro de alunos e a série `V2.x` monta a estrutura acadêmica e as matrículas.

O Flyway roda com `baselineOnMigrate=true` e `connectRetries=60`, o que torna a subida resiliente à latência de inicialização do MySQL.

### 2.2 `ms-backend` — API REST

Implementa **Clean Architecture / Arquitetura Hexagonal**, com o domínio isolado de framework e infraestrutura. A regra de dependência aponta sempre para dentro: `infrastructure` conhece `application`, que conhece `domain`; o inverso nunca ocorre.

```
ms-backend/src/main/java/br/com/techne/msbackend/
├── domain/model/                  # entidades de negócio puras (POJOs, sem anotações de framework)
│   ├── Aluno, UnidadeEnsino, Curso, Disciplina, Turma, Matricula
│   └── StatusMatricula, TurnoTurma, ModalidadeCurso   (enums com validação via from())
├── application/
│   ├── ports/                     # interfaces de saída (AlunoPort, MatriculaPort, ...)
│   ├── usecases/                  # interfaces de entrada (CreateMatriculaUseCase, ...)
│   │   └── interactors/           # implementações das regras de negócio
│   └── model/PageResult           # abstração de paginação independente do Spring
└── infrastructure/
    ├── controller/
    │   ├── contracts/             # interfaces com @RequestMapping e anotações OpenAPI
    │   ├── impl/                  # implementações dos endpoints REST
    │   └── dto/                   # Create*/Update*Request, Get*/Create*Response, PagedResponse
    ├── persistence/
    │   ├── entity/                # entidades JPA (@Entity, mapeamento das tabelas T_*)
    │   └── repository/            # Spring Data JPA repositories
    ├── adapters/                  # implementam os Ports usando os repositories JPA
    ├── mapper/                    # conversão domínio ↔ entidade ↔ DTO
    ├── exception/                 # GlobalExceptionHandler (RFC 7807 / ProblemDetail)
    └── config/                    # CorsConfig, OpenApiConfig, RequestLoggingFilter
```

**Fluxo de uma requisição através das camadas:**

```mermaid
flowchart LR
    REQ["HTTP<br/>Request"] --> CTRL["Controller<br/>(impl)"]
    CTRL --> DTOM["Mapper<br/>DTO → Domínio"]
    DTOM --> UC["UseCase<br/>(interface)"]
    UC --> INT["Interactor<br/>regras de negócio"]
    INT --> PORT["Port<br/>(interface)"]
    PORT --> ADP["JpaAdapter"]
    ADP --> REPO["JpaRepository"]
    REPO --> DB[("MySQL")]

    style INT fill:#e8f0fe,stroke:#1a73e8
    style UC fill:#e8f0fe,stroke:#1a73e8
    style PORT fill:#e8f0fe,stroke:#1a73e8
```

Decisões de projeto relevantes:

- **`ddl-auto: none`** — o Hibernate nunca altera o schema. O banco é propriedade exclusiva do `db-flyway`, o que evita divergência entre ambientes.
- **Contratos de API em interfaces separadas** (`controller/contracts`) — mantém as anotações Swagger/OpenAPI fora das implementações, deixando os controllers enxutos.
- **Chaves de negócio nas rotas** — os endpoints usam códigos naturais (`reg_academico`, `cod_curso`, `cod_turma`) em vez de IDs numéricos, o que desacopla a API das chaves substitutas do banco.
- **`open-in-view: false`** — impede *lazy loading* fora da camada transacional, forçando o carregamento explícito nos adapters.
- **Tratamento de erros centralizado** — `IllegalArgumentException` vira `404`, `IllegalStateException` (violação de regra de negócio) vira `400`, erros de validação Bean Validation viram `400` com o detalhamento por campo. Todas as respostas de erro usam `ProblemDetail`.

Os testes unitários cobrem os interactors (`src/test/java/.../interactors/`), com H2 em memória para os testes de contexto.

### 2.3 `pg-front` — interface web

Aplicação Angular 21 *standalone* (sem `NgModule`), usando **signals** para estado reativo e Angular Material para a camada visual.

```
pg-front/src/app/
├── app.routes.ts                 # define as duas áreas funcionais da aplicação
├── components/navbar/
├── models/                       # interfaces TypeScript espelhando os DTOs da API
│   └── aluno, curso, disciplina, turma, unidade-ensino, matricula, page-response
├── services/                     # camada de acesso HTTP (um service por recurso)
│   ├── aluno, curso, disciplina, turma, unidade-ensino, matricula .service.ts
│   └── matricula-state.service.ts   # estado do wizard, compartilhado entre passos
├── pages/
│   ├── home/
│   ├── matricula/                # MÓDULO MATRÍCULA — wizard público
│   │   ├── passo-unidade-curso/
│   │   ├── passo-turma/
│   │   ├── passo-aluno/
│   │   └── matricula-sucesso/
│   └── manager/                  # MÓDULO COORDENAÇÃO — área administrativa
│       ├── manager-layout/       # layout com abas, usa <router-outlet> filho
│       ├── alunos/  cursos/  disciplinas/  turmas/  matriculas/
└── utils/br-masks.ts             # máscaras e validadores de CPF, telefone e data
```

O roteamento reflete diretamente a separação funcional do sistema:

| Rota | Componente | Módulo |
|---|---|---|
| `/` | `Home` | — |
| `/matricula` | `PassoUnidadeCurso` | Matrícula |
| `/matricula/turma` | `PassoTurma` | Matrícula |
| `/matricula/aluno` | `PassoAluno` | Matrícula |
| `/matricula/sucesso` | `MatriculaSucesso` | Matrícula |
| `/manager/alunos` | `ManagerAlunos` | Coordenação |
| `/manager/cursos` | `ManagerCursos` | Coordenação |
| `/manager/disciplinas` | `ManagerDisciplinas` | Coordenação |
| `/manager/turmas` | `ManagerTurmas` | Coordenação |
| `/manager/matriculas` | `ManagerMatriculas` | Coordenação |

O `MatriculaStateService` é o que dá coesão ao wizard: ele mantém um único signal `MatriculaSelecao` com unidade, curso, turma e aluno. Cada passo valida se o estado anterior existe e redireciona para `/matricula` caso contrário, impedindo acesso direto a um passo intermediário por URL. Ao definir uma nova unidade/curso, os passos posteriores são zerados em cascata.

---

## 3. Como os projetos se relacionam

```mermaid
flowchart TB
    subgraph P3["pg-front (Angular)"]
        direction TB
        PAGES["Pages<br/>matricula/ + manager/"]
        SVC["Services HTTP"]
        MODELS["Models TS"]
        PAGES --> SVC
        SVC -.-> MODELS
    end

    subgraph P2["ms-backend (Spring Boot)"]
        direction TB
        CTRL["Controllers + DTOs"]
        APP["UseCases / Interactors"]
        DOM["Domain Model"]
        PERS["Adapters + JPA Entities"]
        CTRL --> APP
        APP --> DOM
        APP --> PERS
    end

    subgraph P1["db-flyway (SQL)"]
        direction TB
        MIGS["Migrations V1..V2.9"]
    end

    DBASE[("MySQL<br/>schema ms_backend")]

    SVC ==>|"REST / JSON<br/>http://localhost:8060"| CTRL
    PERS ==>|"JDBC"| DBASE
    MIGS ==>|"DDL + DML<br/>define o schema"| DBASE

    MIGS -.->|"contrato de schema<br/>(ddl-auto: none)"| PERS
    CTRL -.->|"contrato de API<br/>(DTOs ↔ interfaces TS)"| MODELS
```

Existem **três contratos** que ligam os projetos:

1. **Contrato de schema — `db-flyway` → `ms-backend`.** As entidades JPA em `infrastructure/persistence/entity` mapeiam exatamente as tabelas criadas pelas migrations. Como o Hibernate roda com `ddl-auto: none`, qualquer alteração estrutural precisa começar por uma nova migration; a entidade JPA apenas acompanha. Essa é uma dependência de *build/deploy*, não de código: os projetos não compartilham artefato Maven.

2. **Contrato de API — `ms-backend` → `pg-front`.** Os DTOs de request/response do backend são espelhados manualmente pelas interfaces em `pg-front/src/app/models`. A documentação viva desse contrato é o Swagger, exposto em `http://localhost:8060/swagger-ui.html`.

3. **Contrato de rede — `pg-front` → `ms-backend`.** Existem dois modos de resolução do endereço da API:

   - **Desenvolvimento:** `environment.ts` define `apiUrl: 'http://localhost:8060'`. As chamadas saem direto do navegador para o backend, e o `CorsConfig` do Spring libera as origens `http://localhost:4200` e `http://127.0.0.1:4200`, com todos os métodos usados pela API e `allowCredentials = true`.
   - **Produção/Docker:** `environment.prod.ts` define `apiUrl: ''` (URLs relativas). O nginx da imagem do `pg-front` faz `proxy_pass` de cada prefixo de recurso para `http://ms-backend:8060`, resolvido pelo DNS interno da rede Docker. Como tudo passa a ser mesma origem, não há CORS envolvido.

### Mapa de endpoints consumidos

| Recurso | Endpoints | Consumido por |
|---|---|---|
| `/alunos` | `POST`, `GET`, `GET /{reg_academico}`, `PUT /{reg_academico}`, `DELETE /{reg_academico}` | Matrícula (POST) e Coordenação (CRUD) |
| `/unidades-ensino` | `POST`, `GET`, `GET /{cod_unidade}`, `PUT /{cod_unidade}`, `DELETE /{cod_unidade}` | Matrícula (GET) e Coordenação (seleção em cursos/turmas) |
| `/cursos` | `POST`, `GET`, `GET /{cod_curso}`, `PUT /{cod_curso}`, `DELETE /{cod_curso}` | Matrícula (GET) e Coordenação (CRUD) |
| `/disciplinas` | `POST`, `GET` (aceita `?codCurso=`), `GET /{cod_curso}/{cod_disciplina}`, `PUT /{cod_curso}/{cod_disciplina}`, `DELETE /{cod_curso}/{cod_disciplina}` | Coordenação |
| `/turmas` | `POST`, `GET`, `GET /{cod_turma}`, `PUT /{cod_turma}`, `DELETE /{cod_turma}` | Matrícula (GET) e Coordenação (CRUD) |
| `/matriculas` | `POST`, `GET`, `GET /aluno/{reg_academico}`, `GET /turma/{cod_turma}`, `PUT /{id}/confirmar`, `PUT /{id}/cancelar` | Matrícula (POST) e Coordenação (listagem, confirmação, cancelamento) |
| `/api/health` | `GET` | Monitoramento |

Todas as listagens são paginadas via *query params* `page` (base 0, default `0`) e `size` (default `10`), e retornam o envelope `PagedResponse` com os campos `content`, `page`, `size`, `totalElements` e `totalPages`. A interface `PageResponse<T>` do front espelha exatamente esse envelope.

`GET /disciplinas` é a única listagem com filtro além da paginação: o parâmetro opcional `codCurso` restringe o resultado a um curso. Nos demais recursos, filtros equivalentes são aplicados no cliente — por exemplo, o `PassoTurma` carrega as turmas com `size = LOOKUP_PAGE_SIZE` (1000, definido em `models/page-response.ts`) e filtra por curso e disponibilidade de vaga em memória. É um atalho aceitável no volume atual, mas é o primeiro ponto a revisitar quando a base crescer.

Os `DELETE` de todos os recursos são **exclusões lógicas**: os interactors `Delete*Interactor` carregam a entidade, marcam `ativo = false` e persistem. Nenhum registro é removido fisicamente, o que preserva a integridade referencial com as matrículas já emitidas.

---

## 4. Modelo de dados

### 4.1 Diagrama entidade-relacionamento

```mermaid
erDiagram
    T_UNIDADE_ENSINO ||--o{ T_CURSO : "oferta"
    T_CURSO          ||--o{ T_DISCIPLINA : "possui grade"
    T_CURSO          ||--o{ T_TURMA : "abre"
    T_ALUNO          ||--o{ T_MATRICULA : "realiza"
    T_TURMA          ||--o{ T_MATRICULA : "aloca"
    T_CURSO          ||--o{ T_MATRICULA : "referencia"
    T_UNIDADE_ENSINO ||--o{ T_MATRICULA : "referencia"

    T_ALUNO {
        BIGINT       ID_ALUNO         PK "AUTO_INCREMENT"
        VARCHAR_30   REG_ACADEMICO    UK "NOT NULL, gerado por trigger"
        VARCHAR_150  NOME_ALUNO          "NOT NULL"
        VARCHAR_150  EMAIL            UK "NOT NULL"
        VARCHAR_11   CPF              UK "NOT NULL, apenas dígitos"
        DATE         DATA_NASCIMENTO     "NOT NULL"
        VARCHAR_20   NUM_TELEFONE        "NULL"
        TINYINT_1    ATIVO               "NOT NULL, default 1"
    }

    T_UNIDADE_ENSINO {
        BIGINT       ID_UNIDADE_ENSINO PK "AUTO_INCREMENT"
        VARCHAR_20   COD_UNIDADE       UK "NOT NULL"
        VARCHAR_150  NOME_UNIDADE         "NOT NULL"
        VARCHAR_14   CNPJ              UK "NULL"
        VARCHAR_150  EMAIL                "NULL"
        VARCHAR_20   NUM_TELEFONE         "NULL"
        VARCHAR_200  ENDERECO             "NULL"
        VARCHAR_100  CIDADE               "NULL"
        CHAR_2       UF                   "NULL"
        VARCHAR_8    CEP                  "NULL"
        TINYINT_1    ATIVO                "NOT NULL, default 1"
    }

    T_CURSO {
        BIGINT       ID_CURSO          PK "AUTO_INCREMENT"
        BIGINT       ID_UNIDADE_ENSINO FK "NOT NULL"
        VARCHAR_20   COD_CURSO         UK "NOT NULL"
        VARCHAR_150  NOME_CURSO           "NOT NULL"
        VARCHAR_500  DESCRICAO            "NULL"
        INT          CARGA_HORARIA        "NOT NULL"
        VARCHAR_30   MODALIDADE           "NOT NULL, enum ModalidadeCurso"
        TINYINT_1    ATIVO                "NOT NULL, default 1"
    }

    T_DISCIPLINA {
        BIGINT       ID_DISCIPLINA   PK "AUTO_INCREMENT"
        BIGINT       ID_CURSO        FK "NOT NULL"
        VARCHAR_20   COD_DISCIPLINA  UK "NOT NULL, único por curso"
        VARCHAR_150  NOME_DISCIPLINA    "NOT NULL"
        INT          CARGA_HORARIA      "NOT NULL"
        TINYINT      NUM_PERIODO        "NULL"
        TINYINT_1    ATIVO              "NOT NULL, default 1"
    }

    T_TURMA {
        BIGINT       ID_TURMA     PK "AUTO_INCREMENT"
        BIGINT       ID_CURSO     FK "NOT NULL"
        VARCHAR_20   COD_TURMA    UK "NOT NULL"
        VARCHAR_100  NOME_TURMA      "NOT NULL"
        SMALLINT     ANO_LETIVO      "NOT NULL"
        TINYINT      SEMESTRE        "NOT NULL"
        VARCHAR_20   TURNO           "NOT NULL, enum TurnoTurma"
        INT          VAGAS           "NOT NULL, vagas remanescentes"
        DATE         DATA_INICIO     "NULL"
        DATE         DATA_FIM        "NULL"
        TINYINT_1    ATIVO           "NOT NULL, default 1"
    }

    T_MATRICULA {
        BIGINT       ID_MATRICULA      PK "AUTO_INCREMENT"
        BIGINT       ID_ALUNO          FK "NOT NULL"
        BIGINT       ID_UNIDADE_ENSINO FK "NOT NULL"
        BIGINT       ID_CURSO          FK "NOT NULL"
        BIGINT       ID_TURMA          FK "NOT NULL"
        VARCHAR_20   STATUS               "NOT NULL, default PENDENTE"
        DATETIME     DATA_MATRICULA       "NOT NULL, default CURRENT_TIMESTAMP"
    }
```

Todas as tabelas usam `ENGINE=InnoDB`, `CHARSET=utf8mb4` e `COLLATE=utf8mb4_unicode_ci`.

### 4.2 Estrutura das tabelas

#### `T_ALUNO`

Cadastro de alunos. É a única tabela sem dependências de chave estrangeira.

| Coluna | Tipo | Nulo | Restrição | Observação |
|---|---|---|---|---|
| `ID_ALUNO` | `BIGINT` | Não | PK, `AUTO_INCREMENT` | Chave substituta |
| `REG_ACADEMICO` | `VARCHAR(30)` | Não | `UK_T_ALUNO_REG_ACADEMICO` | Chave de negócio usada nas rotas da API |
| `NOME_ALUNO` | `VARCHAR(150)` | Não | — | |
| `EMAIL` | `VARCHAR(150)` | Não | `UK_T_ALUNO_EMAIL` | |
| `CPF` | `VARCHAR(11)` | Não | `UK_T_ALUNO_CPF` | Armazenado somente com dígitos |
| `DATA_NASCIMENTO` | `DATE` | Não | — | |
| `NUM_TELEFONE` | `VARCHAR(20)` | Sim | — | Somente dígitos |
| `ATIVO` | `TINYINT(1)` | Não | default `1` | Exclusão lógica |

**Trigger `TRG_T_ALUNO_BI_REG_ACADEMICO`** (migration `V1.1`): antes de cada `INSERT`, se `REG_ACADEMICO` vier nulo ou vazio, o registro acadêmico é gerado automaticamente pelo banco no formato:

```
[3 letras]     iniciais do 1º, 2º e 3º nomes (letra aleatória quando o nome tem menos partes)
[8 dígitos]    data corrente no formato YYYYMMDD
[5 caracteres] sufixo alfanumérico aleatório
```

Exemplo para "Marcos Campos Silva" cadastrado em 31/07/2026: `MCS202607311A9XK`. Isso permite que o front envie o cadastro do aluno sem precisar calcular a matrícula, e centraliza a regra no banco.

#### `T_UNIDADE_ENSINO`

Campus ou polo de ensino. Raiz da hierarquia acadêmica.

| Coluna | Tipo | Nulo | Restrição |
|---|---|---|---|
| `ID_UNIDADE_ENSINO` | `BIGINT` | Não | PK, `AUTO_INCREMENT` |
| `COD_UNIDADE` | `VARCHAR(20)` | Não | `UK_T_UNIDADE_ENSINO_COD` |
| `NOME_UNIDADE` | `VARCHAR(150)` | Não | — |
| `CNPJ` | `VARCHAR(14)` | Sim | `UK_T_UNIDADE_ENSINO_CNPJ` |
| `EMAIL` | `VARCHAR(150)` | Sim | — |
| `NUM_TELEFONE` | `VARCHAR(20)` | Sim | — |
| `ENDERECO` | `VARCHAR(200)` | Sim | — |
| `CIDADE` | `VARCHAR(100)` | Sim | — |
| `UF` | `CHAR(2)` | Sim | — |
| `CEP` | `VARCHAR(8)` | Sim | — |
| `ATIVO` | `TINYINT(1)` | Não | default `1` |

#### `T_CURSO`

Curso ofertado por uma unidade.

| Coluna | Tipo | Nulo | Restrição |
|---|---|---|---|
| `ID_CURSO` | `BIGINT` | Não | PK, `AUTO_INCREMENT` |
| `ID_UNIDADE_ENSINO` | `BIGINT` | Não | FK → `T_UNIDADE_ENSINO` (`FK_T_CURSO_UNIDADE`) |
| `COD_CURSO` | `VARCHAR(20)` | Não | `UK_T_CURSO_COD` |
| `NOME_CURSO` | `VARCHAR(150)` | Não | — |
| `DESCRICAO` | `VARCHAR(500)` | Sim | — |
| `CARGA_HORARIA` | `INT` | Não | — |
| `MODALIDADE` | `VARCHAR(30)` | Não | `PRESENCIAL` \| `HIBRIDO` \| `EAD` |
| `ATIVO` | `TINYINT(1)` | Não | default `1` |

A validação da modalidade é feita na aplicação, pelo enum `ModalidadeCurso`.

#### `T_DISCIPLINA`

Componente curricular de um curso.

| Coluna | Tipo | Nulo | Restrição |
|---|---|---|---|
| `ID_DISCIPLINA` | `BIGINT` | Não | PK, `AUTO_INCREMENT` |
| `ID_CURSO` | `BIGINT` | Não | FK → `T_CURSO` (`FK_T_DISCIPLINA_CURSO`) |
| `COD_DISCIPLINA` | `VARCHAR(20)` | Não | `UK_T_DISCIPLINA_CURSO_COD (ID_CURSO, COD_DISCIPLINA)` |
| `NOME_DISCIPLINA` | `VARCHAR(150)` | Não | — |
| `CARGA_HORARIA` | `INT` | Não | — |
| `NUM_PERIODO` | `TINYINT` | Sim | Período/semestre da grade |
| `ATIVO` | `TINYINT(1)` | Não | default `1` |

A unicidade do código é **composta com o curso**, e não global. Por isso os endpoints de disciplina usam o caminho `/{cod_curso}/{cod_disciplina}`. A disciplina compõe a grade curricular, mas não participa do processo de matrícula — a matrícula é feita na turma, não em disciplinas individuais.

#### `T_TURMA`

Oferta concreta de um curso em um período letivo.

| Coluna | Tipo | Nulo | Restrição |
|---|---|---|---|
| `ID_TURMA` | `BIGINT` | Não | PK, `AUTO_INCREMENT` |
| `ID_CURSO` | `BIGINT` | Não | FK → `T_CURSO` (`FK_T_TURMA_CURSO`) |
| `COD_TURMA` | `VARCHAR(20)` | Não | `UK_T_TURMA_COD` |
| `NOME_TURMA` | `VARCHAR(100)` | Não | — |
| `ANO_LETIVO` | `SMALLINT` | Não | — |
| `SEMESTRE` | `TINYINT` | Não | — |
| `TURNO` | `VARCHAR(20)` | Não | `MATUTINO` \| `VESPERTINO` \| `NOTURNO` \| `INTEGRAL` \| `EAD` |
| `VAGAS` | `INT` | Não | Vagas **remanescentes** |
| `DATA_INICIO` | `DATE` | Sim | — |
| `DATA_FIM` | `DATE` | Sim | — |
| `ATIVO` | `TINYINT(1)` | Não | default `1` |

`VAGAS` é um contador decrescente, não a capacidade total: cada matrícula criada decrementa o valor e cada cancelamento o devolve. Turmas com `VAGAS = 0` deixam de aparecer na seleção do wizard de matrícula.

#### `T_MATRICULA`

Vínculo entre aluno e turma. É a tabela central do domínio.

| Coluna | Tipo | Nulo | Restrição |
|---|---|---|---|
| `ID_MATRICULA` | `BIGINT` | Não | PK, `AUTO_INCREMENT` |
| `ID_ALUNO` | `BIGINT` | Não | FK → `T_ALUNO` (`FK_T_MATRICULA_ALUNO`) |
| `ID_UNIDADE_ENSINO` | `BIGINT` | Não | FK → `T_UNIDADE_ENSINO` (`FK_T_MATRICULA_UNIDADE`) |
| `ID_CURSO` | `BIGINT` | Não | FK → `T_CURSO` (`FK_T_MATRICULA_CURSO`) |
| `ID_TURMA` | `BIGINT` | Não | FK → `T_TURMA` (`FK_T_MATRICULA_TURMA`) |
| `STATUS` | `VARCHAR(20)` | Não | `CK_T_MATRICULA_STATUS`: `PENDENTE` \| `CONFIRMADA` \| `CANCELADA`; default `PENDENTE` |
| `DATA_MATRICULA` | `DATETIME` | Não | default `CURRENT_TIMESTAMP` |

Restrições de integridade que merecem destaque:

- **`UK_T_MATRICULA_ALUNO_TURMA (ID_ALUNO, ID_TURMA)`** — impede matrícula duplicada do mesmo aluno na mesma turma no nível do banco. A mesma regra é verificada antes na aplicação (`matriculaPort.existePorAlunoETurma`), para produzir uma mensagem de erro legível em vez de um erro de constraint.
- **`CK_T_MATRICULA_STATUS`** — *check constraint* que garante a consistência do status mesmo em escritas fora da aplicação.
- **Redundância intencional de `ID_UNIDADE_ENSINO` e `ID_CURSO`** — ambos são deriváveis via `T_TURMA → T_CURSO → T_UNIDADE_ENSINO`. São desnormalizados na matrícula para preservar o contexto histórico do ato de matrícula e simplificar as consultas de listagem. A coerência entre eles é validada pelo `CreateMatriculaInteractor`, que rejeita curso fora da unidade ou turma fora do curso.

---

## 5. Casos de uso

O sistema atende dois atores com objetivos e telas distintos. O **Candidato/Aluno** percorre um fluxo linear de autoatendimento em `/matricula`; o **Coordenador** administra o catálogo acadêmico e faz a gestão das matrículas em `/manager`.

### 5.1 Visão geral dos atores e módulos

```mermaid
flowchart LR
    ALUNO(["ATOR<br/>Candidato / Aluno"])
    COORD(["ATOR<br/>Coordenador"])

    MAT["MÓDULO MATRÍCULA<br/>rota /matricula<br/>UC01 a UC07<br/>wizard público de autoatendimento"]
    CRD["MÓDULO COORDENAÇÃO<br/>rota /manager<br/>UC10 a UC16<br/>gestão do catálogo e das matrículas"]

    ALUNO --- MAT
    COORD --- CRD

    MAT ==>|"matrícula criada em PENDENTE<br/>entra na fila de análise"| CRD
    CRD -.->|"catálogo disponível para seleção:<br/>unidades, cursos e turmas com vaga"| MAT

    style MAT fill:#eef6ff,stroke:#1a73e8,stroke-width:2px
    style CRD fill:#fff5e6,stroke:#e8710a,stroke-width:2px
    style ALUNO fill:#d2e3fc,stroke:#1a73e8,stroke-width:2px
    style COORD fill:#feefc3,stroke:#e8710a,stroke-width:2px
```

Os dois módulos formam um ciclo: a Coordenação mantém o catálogo acadêmico (unidades, cursos, turmas e vagas) que alimenta as opções do wizard; o wizard devolve matrículas pendentes que voltam para a análise da Coordenação. Nenhuma matrícula nasce confirmada — a confirmação é sempre um ato administrativo.

### 5.2 Módulo Matrícula

Fluxo público de autoatendimento, sem autenticação, guiado por um wizard de três passos mais a tela de sucesso.

```mermaid
flowchart LR
    ALUNO(["ATOR<br/>Candidato / Aluno"])

    UC01(["UC01 · Selecionar unidade de ensino"])
    UC02(["UC02 · Selecionar curso da unidade"])
    UC03(["UC03 · Escolher turma com vaga"])
    UC04(["UC04 · Informar dados pessoais"])
    UC05(["UC05 · Conferir dados da matrícula"])
    UC06(["UC06 · Efetivar matrícula"])
    UC07(["UC07 · Visualizar confirmação e RA"])

    ALUNO --- UC01
    ALUNO --- UC02
    ALUNO --- UC03
    ALUNO --- UC04
    ALUNO --- UC05
    ALUNO --- UC06
    ALUNO --- UC07

    UC06 -.->|"«include» cadastra aluno e gera RA"| UC04
    UC06 -.->|"«include» decrementa vaga da turma"| UC03

    style ALUNO fill:#d2e3fc,stroke:#1a73e8,stroke-width:2px
    style UC06 fill:#e8f0fe,stroke:#1a73e8,stroke-width:2px
```

| ID | Caso de uso | Tela | Endpoints |
|---|---|---|---|
| UC01 | Selecionar unidade de ensino | `/matricula` | `GET /unidades-ensino` |
| UC02 | Selecionar curso da unidade | `/matricula` | `GET /cursos` |
| UC03 | Escolher turma com vaga disponível | `/matricula/turma` | `GET /turmas` |
| UC04 | Informar dados pessoais (nome, e-mail, CPF, nascimento, telefone) | `/matricula/aluno` | — |
| UC05 | Conferir os dados antes de efetivar | `/matricula/aluno` (etapa `revisao`) | — |
| UC06 | Efetivar a matrícula | `/matricula/aluno` | `POST /alunos` → `POST /matriculas` |
| UC07 | Visualizar confirmação e registro acadêmico | `/matricula/sucesso` | — |

Características do módulo:

- **Navegação com guarda de estado.** Cada passo verifica o `MatriculaStateService` no `ngOnInit` e redireciona para o início do wizard se o estado anterior não existir.
- **Filtro de disponibilidade.** O `PassoTurma` só exibe turmas cujo `codigoCurso` bate com o curso escolhido **e** que tenham `vagas > 0`.
- **Validação no cliente.** CPF (com dígito verificador), telefone brasileiro e data de nascimento são validados em `utils/br-masks.ts` antes do envio.
- **Efetivação em duas chamadas encadeadas.** O `PassoAluno` cria o aluno e, com o registro acadêmico retornado pelo backend (gerado pela trigger), cria a matrícula — usando `switchMap` para encadear e falhar de forma atômica do ponto de vista da UI.
- **Resultado sempre `PENDENTE`.** O aluno não confirma a própria matrícula; ela nasce pendente de análise da coordenação.

### 5.3 Módulo Coordenação

Área administrativa com layout de abas (`ManagerLayout`) e um `router-outlet` filho. Cada aba é uma tela de listagem paginada com diálogos de detalhe e edição.

```mermaid
flowchart LR
    COORD(["ATOR<br/>Coordenador"])

    UC10(["UC10 · Gerenciar alunos"])
    UC11(["UC11 · Gerenciar cursos"])
    UC12(["UC12 · Gerenciar disciplinas"])
    UC13(["UC13 · Gerenciar turmas"])
    UC14(["UC14 · Consultar matrículas"])
    UC15(["UC15 · Confirmar matrícula"])
    UC16(["UC16 · Cancelar matrícula"])

    COORD --- UC10
    COORD --- UC11
    COORD --- UC12
    COORD --- UC13
    COORD --- UC14
    COORD --- UC15
    COORD --- UC16

    UC15 -.->|"«extend» somente se status PENDENTE"| UC14
    UC16 -.->|"«extend» devolve a vaga à turma"| UC14
    UC13 -.->|"«include» seleciona curso e unidade"| UC11
    UC12 -.->|"«include» seleciona curso da grade"| UC11

    style COORD fill:#feefc3,stroke:#e8710a,stroke-width:2px
    style UC14 fill:#fff5e6,stroke:#e8710a,stroke-width:2px
```

| ID | Caso de uso | Tela | Endpoints |
|---|---|---|---|
| UC10 | Gerenciar alunos (criar, consultar, editar, inativar) | `/manager/alunos` | `POST`, `GET`, `PUT`, `DELETE /alunos` |
| UC11 | Gerenciar cursos, vinculando à unidade de ensino | `/manager/cursos` | `POST`, `GET`, `PUT`, `DELETE /cursos` + `GET /unidades-ensino` |
| UC12 | Gerenciar disciplinas da grade de um curso | `/manager/disciplinas` | `POST`, `GET`, `PUT`, `DELETE /disciplinas` |
| UC13 | Gerenciar turmas (período, turno, vagas) | `/manager/turmas` | `POST`, `GET`, `PUT`, `DELETE /turmas` + `GET /cursos`, `GET /unidades-ensino` |
| UC14 | Consultar matrículas com paginação e detalhamento | `/manager/matriculas` | `GET /matriculas` |
| UC15 | Confirmar matrícula pendente | `/manager/matriculas` (diálogo) | `PUT /matriculas/{id}/confirmar` |
| UC16 | Cancelar matrícula | `/manager/matriculas` (diálogo) | `PUT /matriculas/{id}/cancelar` |

Observações sobre o estado atual da implementação:

- **Não há autenticação nem autorização.** A separação entre os módulos é apenas de rota e navegação; qualquer usuário com a URL alcança `/manager`. Introduzir controle de acesso (por exemplo, Spring Security com JWT e um `CanActivate` no Angular) é a evolução natural desta arquitetura, e a fronteira entre os dois módulos já está desenhada para receber esse controle.
- **Unidades de ensino não têm tela de CRUD.** A API expõe o recurso completo e o front o consome para leitura (montagem de seletores em cursos e turmas), mas a manutenção do cadastro é feita hoje pelas migrations de carga ou diretamente pela API.
- **Exclusões são lógicas.** O `DELETE` marca `ATIVO = 0` em vez de remover o registro, preservando a integridade referencial com as matrículas já existentes.

---

## 6. Fluxos principais

### 6.1 Efetivação de uma matrícula

```mermaid
sequenceDiagram
    autonumber
    actor A as Candidato
    participant F as pg-front<br/>(PassoAluno)
    participant CA as AlunoController
    participant IA as CreateAlunoInteractor
    participant CM as MatriculaController
    participant IM as CreateMatriculaInteractor
    participant DB as MySQL

    A->>F: preenche dados e confirma revisão
    F->>CA: POST /alunos
    CA->>IA: execute(Aluno)
    IA->>DB: INSERT T_ALUNO
    Note over DB: trigger gera<br/>REG_ACADEMICO
    DB-->>IA: aluno + RA
    IA-->>CA: Aluno
    CA-->>F: 201 { registroAcademico, nome }

    F->>CM: POST /matriculas<br/>{ RA, codUnidade, codCurso, codTurma }
    CM->>IM: execute(Matricula)

    IM->>DB: busca aluno por RA
    IM->>DB: busca unidade por código
    IM->>DB: busca curso por código
    IM->>DB: busca turma por código

    Note over IM: valida ativo=true em<br/>aluno, unidade, curso e turma
    Note over IM: valida curso ∈ unidade<br/>e turma ∈ curso
    Note over IM: valida matrícula não<br/>duplicada e vagas > 0

    IM->>DB: UPDATE T_TURMA<br/>SET VAGAS = VAGAS - 1
    IM->>DB: INSERT T_MATRICULA<br/>STATUS = 'PENDENTE'
    DB-->>IM: matrícula persistida
    IM-->>CM: Matricula
    CM-->>F: 201 { id, status: PENDENTE }
    F->>A: redireciona para /matricula/sucesso
```

Toda a operação do `CreateMatriculaInteractor` roda sob `@Transactional`: se a inserção da matrícula falhar, o decremento de vagas da turma é revertido junto.

Se qualquer validação falhar, o interactor lança `IllegalStateException`, que o `GlobalExceptionHandler` converte em `400 Bad Request` com um `ProblemDetail`. O front exibe o campo `detail` dessa resposta diretamente ao usuário.

### 6.2 Ciclo de vida do status da matrícula

```mermaid
stateDiagram-v2
    [*] --> PENDENTE : POST /matriculas<br/>(vagas − 1)
    PENDENTE --> CONFIRMADA : PUT /{id}/confirmar<br/>(turma precisa estar ativa)
    PENDENTE --> CANCELADA : PUT /{id}/cancelar<br/>(vagas + 1)
    CONFIRMADA --> CANCELADA : PUT /{id}/cancelar<br/>(vagas + 1)
    CANCELADA --> [*]

    note right of CONFIRMADA
        Não altera o contador de vagas:
        a vaga já foi consumida na criação.
    end note

    note right of CANCELADA
        Estado terminal.
        Novo cancelamento retorna erro 400.
    end note
```

Regras aplicadas pelos interactors:

- `ConfirmMatriculaInteractor` — só aceita matrículas em `PENDENTE` e exige que a turma ainda esteja ativa. Qualquer outro status resulta em `400`.
- `CancelMatriculaInteractor` — aceita `PENDENTE` ou `CONFIRMADA` e devolve a vaga à turma. Cancelar uma matrícula já cancelada resulta em `400`, o que evita a devolução duplicada de vagas.

### 6.3 Ordem de inicialização do ambiente

```mermaid
sequenceDiagram
    autonumber
    participant DC as docker compose up
    participant DB as mysql
    participant FW as migrate (Flyway)
    participant API as ms-backend
    participant FE as pg-front (nginx)

    DC->>DB: inicia container
    loop healthcheck a cada 10s
        DB-->>DC: mysqladmin ping
    end
    Note over DC,DB: condition: service_healthy
    DC->>FW: inicia migrations
    FW->>DB: aplica V1 .. V2.9
    FW-->>DC: exit 0
    Note over DC,FW: condition:<br/>service_completed_successfully
    DC->>API: inicia Spring Boot
    API->>DB: valida conexão JDBC<br/>(ddl-auto: none)
    DC->>FE: inicia nginx
    FE-->>API: proxy_pass configurado
```

Esse encadeamento é o que garante que o `ms-backend` nunca suba contra um schema inexistente ou desatualizado — condição necessária porque o Hibernate está configurado para não criar nem alterar tabelas.
