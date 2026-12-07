# Contrato de implementação de tags no front-end

Este guia descreve as rotas e os contratos HTTP existentes para integrar tags à interface. Os exemplos usam caminhos relativos; a origem da API deve ser obtida da configuração do ambiente.

## Autenticação e formato

Todas as rotas de tags exigem o access token JWT do usuário autenticado. Envie-o no cabeçalho:

```http
Authorization: Bearer <access-token>
Content-Type: application/json
```

As respostas de sucesso do CRUD de tags são objetos JSON diretos (não são envolvidas em `data`). As respostas de erro usam o envelope da API.

## Regras das tags

- Cada tag pertence ao usuário autenticado. Não envie `userId`; o servidor determina o proprietário pelo token.
- `name` é obrigatório, não pode ser vazio ou só espaços e aceita até 50 caracteres. O servidor remove espaços no início e no fim.
- O nome deve ser único por usuário, sem diferenciar maiúsculas de minúsculas. Por exemplo, `Trabalho` e `trabalho` são considerados duplicados.
- `color` é opcional (`null` ou omitido) e, quando informado, deve seguir o formato hexadecimal `#RRGGBB`, como `#AABBCC`. A cor é sensível a esse formato; `#abc` não é válido.
- A listagem retorna as tags do usuário autenticado em ordem crescente pelo nome, sem diferenciar maiúsculas de minúsculas.

## Rotas de tags

| Método | Rota | Parâmetros | Sucesso |
|---|---|---|---|
| `GET` | `/api/tags` | Nenhum | `200 OK`, lista de tags (pode ser vazia) |
| `GET` | `/api/tags/{id}` | `id`: identificador numérico no caminho | `200 OK`, uma tag |
| `POST` | `/api/tags` | Body JSON conforme `TagRequest` | `201 Created`, tag criada; cabeçalho `Location` aponta para a nova tag |
| `PUT` | `/api/tags/{id}` | `id`: identificador numérico no caminho; body JSON completo | `200 OK`, tag atualizada |
| `DELETE` | `/api/tags/{id}` | `id`: identificador numérico no caminho | `204 No Content`, sem body |

Não há parâmetros de query nas rotas de tags.

### Body de criação e atualização

`POST` e `PUT` recebem os mesmos campos:

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| `name` | `string` | Sim | Não vazio; máximo de 50 caracteres |
| `color` | `string` ou `null` | Não | `#RRGGBB`; pode ser omitido ou enviado como `null` |

Exemplo:

```json
{
  "name": "Trabalho",
  "color": "#AABBCC"
}
```

Uma resposta individual tem o formato:

```json
{
  "id": 12,
  "name": "Trabalho",
  "color": "#AABBCC"
}
```

Na atualização, envie o objeto completo. Como `color` é opcional, omiti-lo ou enviá-lo como `null` deixa a tag sem cor.

Exemplo de resposta de `GET /api/tags`:

```json
[
  {
    "id": 12,
    "name": "Trabalho",
    "color": "#AABBCC"
  },
  {
    "id": 15,
    "name": "Viagem",
    "color": null
  }
]
```

## Associação de tags às tarefas

Não existe uma rota separada para associar tags. Ao criar ou atualizar uma tarefa em `/api/tasks`, use `tagIds`, uma lista de identificadores das tags do usuário autenticado:

```json
{
  "title": "Revisar protótipo",
  "tagIds": [12, 15]
}
```

Cada item de `tagIds` deve ser um número inteiro positivo e corresponder a uma tag do próprio usuário. Se algum identificador não existir ou pertencer a outro usuário, a API responde com o erro `TAG-001`.

Ao consultar, criar ou atualizar uma tarefa, a resposta inclui `tags` como uma lista de objetos resumidos, ordenada pelo nome:

```json
{
  "id": 42,
  "title": "Revisar protótipo",
  "tags": [
    {
      "id": 12,
      "name": "Trabalho",
      "color": "#AABBCC"
    },
    {
      "id": 15,
      "name": "Viagem",
      "color": null
    }
  ]
}
```

O exemplo mostra apenas os campos relevantes de `TaskResponse`; a resposta completa também contém os demais campos da tarefa. Enviar `tagIds` vazio (`[]`), `null` ou omiti-lo remove as associações no cadastro/atualização da tarefa. Como a atualização de tarefa é `PUT`, envie os IDs que devem permanecer associados em cada atualização.

## Erros relevantes

Os erros de negócio e validação retornam `400 Bad Request`. O corpo usa um envelope com `success: false`, `errors`, `path` e `timestamp`:

```json
{
  "success": false,
  "data": null,
  "errors": [
    {
      "code": "TAG-002",
      "message": "Tag com mesmo nome já cadastrada para este usuário."
    }
  ],
  "message": null,
  "path": "/api/tags",
  "traceId": null,
  "timestamp": "2026-12-06T15:25:00"
}
```

| Situação | HTTP | Código/mensagem |
|---|---|---|
| Nome de tag já cadastrado para o usuário | `400` | `TAG-002` — `Tag com mesmo nome já cadastrada para este usuário.` |
| Tag não encontrada ou não pertencente ao usuário | `400` | `TAG-001` — `Tag não encontrada.` |
| Body inválido (nome ou cor) | `400` | A mensagem de validação aparece em `errors`; pode não haver `code` nesse item |
| Token ausente ou inválido | `401` | Envelope de erro com a mensagem de autenticação; pode não haver `code` |

`DELETE` retorna somente o status `204`, sem conteúdo para interpretar. Trate erros pelo status HTTP e use `errors` quando presente para exibir uma mensagem apropriada.