# Subtarefas da API

Subtarefas pertencem a uma tarefa existente e são acessadas por rotas aninhadas. Todas as rotas exigem autenticação Bearer e verificam a propriedade da tarefa-pai pelo usuário autenticado.

## Modelo e regras

- Cada subtarefa tem título, descrição opcional, status de conclusão, posição e timestamps.
- Subtarefas não podem ter outras subtarefas.
- A listagem é ordenada por `position` e, em caso de empate, pelo ID.
- A posição da nova subtarefa é o maior valor atual mais um.
- Uma tarefa não pode ser concluída enquanto tiver subtarefas pendentes.
- Criar uma subtarefa ou reabrir uma subtarefa reabre automaticamente a tarefa-pai concluída.
- Excluir uma tarefa exclui suas subtarefas; excluir uma subtarefa não exclui a tarefa-pai.
- IDs de subtarefas são sempre validados dentro da tarefa-pai informada. Uma subtarefa pertencente a outro pai não é acessível por essa rota.

## Rotas — `/api/tasks/{taskId}/subtasks`

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/api/tasks/{taskId}/subtasks` | Listar subtarefas da tarefa. |
| `GET` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Buscar uma subtarefa. |
| `POST` | `/api/tasks/{taskId}/subtasks` | Criar subtarefa. |
| `PUT` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Atualizar título e descrição. |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/completion` | Atualizar conclusão com `{ "completed": boolean }`. |
| `PUT` | `/api/tasks/{taskId}/subtasks/reorder` | Atualizar posições com `{ "items": [{ "id": number, "position": number }] }`. |
| `DELETE` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Excluir subtarefa. |

### Payloads

Criação e atualização usam o mesmo corpo:

```json
{
  "title": "Revisar documento",
  "description": "Conferir os requisitos"
}
```

`title` é obrigatório e aceita até 200 caracteres; `description` é opcional e aceita até 5000 caracteres. A criação define a subtarefa como não concluída e calcula sua posição automaticamente.

## Persistência

A tabela `subtask` é criada pela migration `V3__create_subtasks.sql` e tem uma chave estrangeira para `task` com exclusão em cascata.

## Erros

- Tarefa-pai inexistente ou não pertencente ao usuário: `TASK_NOT_FOUND`.
- Subtarefa inexistente ou que não pertence à tarefa-pai informada: `SUBTASK_NOT_FOUND`.
- IDs repetidos na reordenação: `SUBTASK_INVALID_ORDER`.
- Tentativa de concluir uma tarefa com subtarefas pendentes: `TASK_HAS_INCOMPLETE_SUBTASKS`.