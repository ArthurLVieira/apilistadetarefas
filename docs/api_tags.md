# Tags da API

Este documento descreve os grupos usados para organizar os endpoints na documentação OpenAPI/Swagger. Os nomes e descrições correspondem às tags declaradas nos controllers.

## Grupos

| Tag | Finalidade | Caminho base | Acesso |
|-----|------------|--------------|--------|
| `Autenticação` | Cadastro, autenticação, renovação de tokens e encerramento de sessões. | `/api/auth` | Público; renovação e encerramento de sessão recebem um refresh token. |
| `Categorias` | Operações de gerenciamento de categorias. | `/api/categories` | Requer autenticação Bearer. |
| `Prioridades` | Consulta das prioridades disponíveis. | `/api/priorities` | Público. |
| `Subtarefas` | Criação e gerenciamento das subtarefas de uma tarefa do usuário autenticado. | `/api/tasks/{taskId}/subtasks` | Requer autenticação Bearer. |
| `Tags` | Gerenciamento das tags do usuário autenticado. | `/api/tags` | Requer autenticação Bearer. |
| `Tarefas` | Criação e gerenciamento das tarefas do usuário autenticado. | `/api/tasks` | Requer autenticação Bearer. |
| `Usuários` | Perfil e recuperação de senha dos usuários. | `/api/users` | Perfil e alteração de senha requerem autenticação Bearer; recuperação de senha é pública. |

## Endpoints por tag

### Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `POST` | `/api/auth/register` | Registrar usuário. |
| `POST` | `/api/auth/login` | Autenticar usuário. |
| `POST` | `/api/auth/refresh` | Renovar tokens de acesso. |
| `POST` | `/api/auth/logout` | Encerrar sessão usando o refresh token. |

Além dos endpoints REST listados, o sistema oferece autenticação OAuth2 com Google pelo Spring Security: `GET /oauth2/authorization/google` inicia o fluxo e `GET /login/oauth2/code/google` recebe o retorno do provedor. Essas rotas não pertencem a `/api` nem são operações dos controllers descritas na especificação OpenAPI; o fluxo depende de `GOOGLE_CLIENT_ID` e `GOOGLE_CLIENT_SECRET`.

### Categorias

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/categories` | Listar categorias. |
| `GET` | `/api/categories/{id}` | Buscar categoria por ID. |
| `POST` | `/api/categories` | Criar categoria. |
| `PUT` | `/api/categories/{id}` | Atualizar categoria. |
| `DELETE` | `/api/categories/{id}` | Excluir categoria. |

### Prioridades

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/priorities` | Listar prioridades disponíveis. |

### Subtarefas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/tasks/{taskId}/subtasks` | Listar subtarefas da tarefa. |
| `GET` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Buscar subtarefa por ID. |
| `POST` | `/api/tasks/{taskId}/subtasks` | Criar subtarefa. |
| `PUT` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Atualizar subtarefa. |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/completion` | Atualizar conclusão. |
| `PUT` | `/api/tasks/{taskId}/subtasks/reorder` | Reordenar subtarefas. |
| `DELETE` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Excluir subtarefa. |

### Tags

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/tags` | Listar tags do usuário autenticado. |
| `GET` | `/api/tags/{id}` | Buscar tag por ID. |
| `POST` | `/api/tags` | Criar tag. |
| `PUT` | `/api/tags/{id}` | Atualizar tag. |
| `DELETE` | `/api/tags/{id}` | Excluir tag. |

### Tarefas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/tasks` | Buscar tarefas; aceita os filtros opcionais `categoryIds`, `tagIds`, `title` e `complet`. |
| `GET` | `/api/tasks/{id}` | Buscar tarefa por ID. |
| `POST` | `/api/tasks` | Criar tarefa. |
| `PUT` | `/api/tasks/{id}` | Atualizar tarefa. |
| `PATCH` | `/api/tasks/{id}/completion` | Atualizar o status de conclusão. |
| `PUT` | `/api/tasks/reorder` | Reordenar tarefas. |
| `DELETE` | `/api/tasks/{id}` | Excluir tarefa. |

### Usuários

| Método | Endpoint | Acesso |
|--------|----------|--------|
| `GET` | `/api/users/me` | Autenticado; consultar perfil. |
| `PUT` | `/api/users/me` | Autenticado; atualizar perfil. |
| `PUT` | `/api/users/me/password` | Autenticado; alterar senha. |
| `POST` | `/api/users/password-reset/request` | Público; solicitar recuperação de senha. |
| `POST` | `/api/users/password-reset/confirm` | Público; confirmar recuperação de senha. |

## Convenções de acesso

- **Público:** não exige access token Bearer.
- **Autenticado:** exige um access token JWT no esquema Bearer, informado pelo botão **Authorize** do Swagger UI.
- A documentação interativa e as especificações OpenAPI são disponibilizadas em `/swagger-ui/index.html`, `/v3/api-docs` e `/v3/api-docs.yaml`, respectivamente.