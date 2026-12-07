# API Lista de Tarefas — Backend

> Documentação da API e dos componentes de servidor existentes neste repositório.
> Itens na seção de roadmap são propostas e ainda não fazem parte da implementação.

---

## Índice

1. [Visão geral](#1-visão-geral)
2. [Stack](#2-stack)
3. [Arquitetura e estrutura](#3-arquitetura-e-estrutura)
4. [Modelo e funcionalidades](#4-modelo-e-funcionalidades)
5. [Segurança](#5-segurança)
6. [Rotas da API](#6-rotas-da-api)
7. [Erros e observabilidade](#7-erros-e-observabilidade)
8. [Próximas implementações propostas](#8-próximas-implementações-propostas)
9. [Configuração e execução](#9-configuração-e-execução)

---

## 1. Visão geral

Este repositório contém uma API REST para gerenciamento de tarefas, subtarefas, categorias, prioridades, tags e usuários. O backend oferece autenticação local e OAuth2 com Google, access tokens JWT e refresh tokens persistidos, recuperação de senha por e-mail, documentação OpenAPI e health check.

---

## 2. Stack

| Tecnologia | Versão declarada | Uso |
|------------|-------------------|-----|
| Java | 25 | Linguagem e runtime |
| Spring Boot | 4.1.2 | Framework da aplicação |
| Spring MVC | Gerenciada pelo Spring Boot | API REST |
| Spring Security | Gerenciada pelo Spring Boot | Autenticação e autorização |
| Spring Data JPA | Gerenciada pelo Spring Boot | Persistência ORM |
| PostgreSQL | Versão não fixada no `pom.xml` | Banco de dados |
| Flyway | Gerenciada pelo Spring Boot | Migrações do banco |
| Spring OAuth2 Client | Gerenciada pelo Spring Boot | Autenticação Google |
| Spring Mail / Thymeleaf | Gerenciada pelo Spring Boot | Envio de e-mail e template de recuperação |
| Springdoc OpenAPI | 3.2.0 | Especificação OpenAPI e Swagger UI |
| JJWT | 0.12.6 | Tokens JWT |
| MapStruct | 1.6.3 | Mapeamento de entidades e DTOs |
| Lombok | 1.18.42 | Redução de boilerplate |
| Spring Actuator | Gerenciada pelo Spring Boot | Health check |

---

## 3. Arquitetura e estrutura

A aplicação está organizada por responsabilidade em camadas:

```text
src/main/java/com/project/apilistadetarefas/
├── config/        # Segurança, CORS, OpenAPI e inicialização de prioridades
├── controller/    # Endpoints REST
├── dto/            # Contratos de entrada e saída (request/response)
├── entity/         # Entidades JPA e enums
├── exception/      # Tratamento global e exceções de negócio
├── mapper/         # Conversão entre entidades e DTOs
├── repository/     # Acesso a dados com Spring Data JPA
├── security/       # JWT, OAuth2, principal, handlers e usuário autenticado
└── service/        # Regras de negócio, tokens, e-mail e validação

src/main/resources/
├── application.yml
├── application-conn.yml
├── db/migration/
└── templates/
```

Os controllers delegam as operações aos serviços. Os serviços aplicam regras de negócio usando repositories, entities e mappers. Os DTOs definem os contratos HTTP; `GlobalExceptionHandler` trata erros de negócio e validação.

---

## 4. Modelo e funcionalidades

### Entidades

| Entidade | Tabela / mapeamento | Relações e propósito |
|----------|--------------------|----------------------|
| `User` | `user` | Conta, provedor de autenticação e perfil |
| `Token` | `token` | Refresh token hasheado associado a um usuário |
| `PasswordResetCode` | Nome físico definido pela convenção JPA | Código de recuperação associado a um usuário |
| `Priority` | `priority` | Nível, cor e ordem de exibição |
| `Category` | `category` | Categoria pertencente a um usuário |
| `Tag` | `tag` | Tag pertencente a um usuário e associada a tarefas |
| `Task` | `task` | Tarefa pertencente a um usuário, com prioridade e categoria opcional |
| `Subtask` | `subtask` | Subtarefa ordenada pertencente a uma tarefa |

As entidades usam identificadores `Long` gerados pelo banco. `User`, `Category`, `Tag`, `Task` e `Subtask` têm `createdAt` e `updatedAt` via Spring Data JPA; `Priority` tem `createdAt`; `Token` define `createdAt` com `Instant.now()` em `@PrePersist`.

### Regras existentes

- **Prioridades:** `LOW`, `MEDIUM`, `HIGH` e `URGENT`. `PriorityInitializerConfig` cria ou atualiza as quatro prioridades ao iniciar a aplicação.
- **Categorias:** nome e cor são validados por usuário; o serviço declara limite de 20, mas a condição atual `count > 20` pode permitir a 21ª categoria. A exclusão limpa a referência nas tarefas, sem excluir as tarefas.
- **Tarefas:** cada registro pertence ao usuário autenticado. A consulta permite filtrar por categorias, título e conclusão; a categoria pode ser nula e a prioridade pode usar o padrão resolvido pelo serviço.
- **Subtarefas:** pertencem a uma tarefa-pai e são acessadas por rotas aninhadas. O usuário é autorizado pela propriedade do pai; não há subtarefas aninhadas. Pais não podem ser concluídos enquanto houver subtarefas abertas, e criar/reabrir uma subtarefa reabre o pai. A exclusão do pai remove os filhos.
- **Reordenação:** `PUT /api/tasks/reorder` atualiza a posição de uma lista de tarefas do usuário autenticado.
- **Senhas:** alteração de senha autenticada e recuperação por código enviado por e-mail, com expiração configurável e limite de tentativas.

---

## 5. Segurança

`SecurityConfig` declara três `SecurityFilterChain`:

| Ordem | Caminho | Regra |
|-------|---------|-------|
| 0 | `/actuator/**` | Permitido pela configuração atual |
| 1 | `/oauth2/**`, `/login/oauth2/**` | Login OAuth2 |
| 2 | `/api/**` | API stateless com JWT Bearer |

Na API, as rotas `/api/auth/**`, os pedidos de recuperação de senha e `GET /api/priorities` são públicos. As demais rotas `/api/**` exigem autenticação.

- `JwtAuthenticationFilter` valida o access token Bearer e `JwtService` gera/valida JWTs.
- `CustomUserDetailsService` carrega o usuário local; `CustomOAuth2UserService` trata a autenticação Google.
- `OAuth2SuccessHandler` emite access e refresh tokens após login OAuth2 e redireciona para a URI configurada em `app.oauth2.redirect-uri`.
- Refresh tokens opacos são armazenados como hash SHA-256. A renovação rotaciona o token; a reutilização de um token revogado revoga os tokens do usuário.
- A validade dos tokens é configurada por `app.jwt.expiresIn`; a aplicação lê o segredo de `JWT_SECRET`.
- `RestAuthenticationEntryPoint` e `RestAccessDeniedHandler` tratam respostas de autenticação e autorização. Senhas são codificadas com BCrypt.

---

## 6. Rotas da API

As rotas abaixo refletem os controllers atuais. Não há paginação implementada nos endpoints de listagem.

### Autenticação — `/api/auth`

| Método | Rota | Acesso |
|--------|------|--------|
| `POST` | `/api/auth/register` | Público |
| `POST` | `/api/auth/login` | Público |
| `POST` | `/api/auth/refresh` | Público |
| `POST` | `/api/auth/logout` | Público; revoga o refresh token recebido |

O fluxo OAuth2 inicia em `GET /oauth2/authorization/google` e usa o callback Spring `/login/oauth2/code/google`.

### Usuários — `/api/users`

| Método | Rota | Acesso |
|--------|------|--------|
| `GET` | `/api/users/me` | Autenticado |
| `PUT` | `/api/users/me` | Autenticado |
| `PUT` | `/api/users/me/password` | Autenticado |
| `POST` | `/api/users/password-reset/request` | Público |
| `POST` | `/api/users/password-reset/confirm` | Público |

### Prioridades — `/api/priorities`

| Método | Rota | Acesso |
|--------|------|--------|
| `GET` | `/api/priorities` | Público |

### Categorias — `/api/categories`

| Método | Rota | Acesso |
|--------|------|--------|
| `GET` | `/api/categories` | Autenticado |
| `GET` | `/api/categories/{id}` | Autenticado |
| `POST` | `/api/categories` | Autenticado |
| `PUT` | `/api/categories/{id}` | Autenticado |
| `DELETE` | `/api/categories/{id}` | Autenticado |

### Tarefas — `/api/tasks`

| Método | Rota | Acesso / observação |
|--------|------|---------------------|
| `GET` | `/api/tasks` | Autenticado; filtros opcionais `categoryIds`, `title` e `complet` |
| `GET` | `/api/tasks/{id}` | Autenticado |
| `POST` | `/api/tasks` | Autenticado |
| `PUT` | `/api/tasks/{id}` | Autenticado; atualiza os campos aceitos por `TaskRequest` |
| `PATCH` | `/api/tasks/{id}/completion` | Autenticado; recebe `{ "completed": boolean }` |
| `PUT` | `/api/tasks/reorder` | Autenticado; recebe os IDs e posições a atualizar |
| `DELETE` | `/api/tasks/{id}` | Autenticado |

### Subtarefas — `/api/tasks/{taskId}/subtasks`

| Método | Rota | Acesso / observação |
|--------|------|---------------------|
| `GET` | `/api/tasks/{taskId}/subtasks` | Autenticado; lista por posição e ID |
| `GET` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Autenticado |
| `POST` | `/api/tasks/{taskId}/subtasks` | Autenticado |
| `PUT` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Autenticado; atualiza título e descrição |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/completion` | Autenticado; recebe `{ "completed": boolean }` |
| `PUT` | `/api/tasks/{taskId}/subtasks/reorder` | Autenticado; recebe os IDs e posições a atualizar |
| `DELETE` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Autenticado |

### Documentação e health check

- Swagger UI: `/swagger-ui/index.html`
- OpenAPI JSON: `/v3/api-docs`
- OpenAPI YAML: `/v3/api-docs.yaml`
- Health check: `/actuator/health` (o Actuator expõe `health` na configuração atual)

---

## 7. Erros e observabilidade

Erros de negócio e de validação retornam HTTP `400` no `GlobalExceptionHandler`. Erros de autenticação/autorização são tratados pelos handlers de segurança.

O envelope de erro usa `ApiResponse` com os campos `success`, `data`, `errors`, `message`, `path`, `traceId` e `timestamp`. No tratamento global atual são preenchidos `success`, `errors`, `path` e `timestamp`; `traceId` não é gerado nesse handler. Respostas de sucesso dos controllers retornam os DTOs diretamente.

O Actuator está configurado para expor o endpoint `health`. A documentação OpenAPI é gerada a partir dos controllers e DTOs via Springdoc.

---

## 8. Próximas implementações propostas

Os itens abaixo são sugestões para o backend; não existem ainda como entidades, endpoints ou migrations neste repositório.

1. **Evoluir a consulta de tarefas:** considerar paginação, ordenação e filtros por intervalo de datas. Hoje a busca aceita somente `categoryIds`, `title` e `complet`.
2. **Operações em lote:** avaliar uma rota para concluir várias tarefas de uma vez, com validação de propriedade e cobertura de testes.
3. **Gestão de conta:** avaliar verificação de e-mail, listagem/revogação de sessões, exclusão de conta e armazenamento de avatar; perfil, alteração de senha e recuperação de senha já existem.
4. **Cobertura e operação:** ampliar testes de integração com PostgreSQL e automatizar build/testes em CI. Já existem testes unitários/de controller e um `Dockerfile` para a aplicação.

---

## 9. Configuração e execução

### Pré-requisitos

- Java 25.
- PostgreSQL configurado para o perfil `conn` ativo em `application.yml`.
- Variáveis de ambiente para conexão com banco, segredo JWT e credenciais Google OAuth2. A configuração de e-mail também deve ser definida para envio real de códigos de recuperação.

O perfil `conn` lê `DB_URL`, configura Flyway com baseline 0 e usa `spring.jpa.hibernate.ddl-auto=update`; há atualmente uma migration versionada em `src/main/resources/db/migration`. Consulte `src/main/resources/application.yml` e `src/main/resources/application-conn.yml` para as propriedades utilizadas. Não versione segredos ou credenciais.

### Executar localmente no Windows

Na raiz do repositório:

```powershell
.\mvnw.cmd spring-boot:run
```

A aplicação usa `PORT` quando definida; o padrão é `8080`. Para compilar e executar os testes:

```powershell
.\mvnw.cmd test
```
Após iniciar a aplicação, consulte `/swagger-ui/index.html` para explorar os contratos da API.

