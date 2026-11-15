# salas-ms

Microsserviço de salas do [Roomflow](https://github.com/pedrobuzolin/roomflow-microsservicos), um sistema de reserva de salas. Para rodar o conjunto completo, use o repositório central.

- **Porta:** 8083
- **Banco:** PostgreSQL `roomflow_salas`, gerenciado com Flyway
- **Stack:** Java 26, Spring Boot 4.1, Spring Data JPA

## Endpoints

Base: `/api/v1/salas`

| Método | Rota | Descrição | Resposta |
|---|---|---|---|
| GET | `/` | Lista as salas **ativas**, ordenadas por nome (sem paginação) | 200 |
| GET | `/{id}` | Busca sala por id, ativa ou não | 200, 404 |
| POST | `/` | Cadastra sala (`nome`, `capacidade`) | 201, 400, 409 |
| PUT | `/{id}` | Atualiza nome e capacidade | 200, 400, 404, 409 |
| PATCH | `/ativar/{id}` | Ativa a sala | 200, 404 |
| PATCH | `/desativar/{id}` | Desativa a sala | 200, 404 |

## Regras

- O nome da sala é único (409 se repetido) e a capacidade deve ser positiva.
- `GET /{id}` devolve **200** com o campo `ativa` verdadeiro ou falso. Consultar uma sala inativa não é erro. Quem recusa reservar uma sala inativa é o reservas-ms, com 400.
- Hoje a desativação não dispara evento. O cancelamento das reservas futuras de uma sala desativada depende da etapa de mensageria.
- Erros seguem o padrão `ProblemDetail` (RFC 9457).

## Como rodar isoladamente

Crie um arquivo `.env` na pasta do serviço (ele não vai para o git) com as credenciais do banco:

```env
DB_USER=roomflow
DB_PASSWORD=troque-esta-senha
```

Depois:

```bash
docker compose up --build
```

O compose sobe a aplicação e o banco (porta 5434 no host). Para rodar pela IDE, defina as variáveis `DB_HOST` (ex.: `localhost:5434`), `DB_USER` e `DB_PASSWORD`.

## Testes

```bash
./mvnw test
```
