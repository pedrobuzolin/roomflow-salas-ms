# salas-ms

[![CI](https://github.com/pedrobuzolin/roomflow-salas-ms/actions/workflows/ci.yml/badge.svg)](https://github.com/pedrobuzolin/roomflow-salas-ms/actions/workflows/ci.yml)

Microsserviço de salas do [Roomflow](https://github.com/pedrobuzolin/roomflow-microsservicos), um sistema de reserva de salas. Para rodar o conjunto completo, use o repositório central.

- **Porta:** 8083
- **Banco:** PostgreSQL `roomflow_salas`, gerenciado com Flyway
- **Stack:** Java 26, Spring Boot 4.1, Spring Data JPA, Spring Security (OAuth2 Resource Server), Testcontainers e springdoc-openapi

## Documentação da API

Com o serviço no ar, o Swagger UI fica em `http://localhost:8083/swagger-ui.html` e o JSON OpenAPI em `http://localhost:8083/v3/api-docs`. As duas rotas são públicas.

Para testar rotas protegidas pelo Swagger UI, faça login em `POST /api/v1/auth/login` (usuarios-ms), copie o `accessToken`, clique em **Authorize** e cole o token, sem a palavra `Bearer`.

## Endpoints

Base: `/api/v1/salas`

| Método | Rota | Acesso | Descrição | Resposta |
|---|---|---|---|---|
| GET | `/` | Autenticado | Lista as salas **ativas**, ordenadas por nome (sem paginação) | 200, 401 |
| GET | `/{id}` | Autenticado | Busca sala por id, ativa ou não | 200, 401, 404 |
| POST | `/` | ADMIN | Cadastra sala (`nome`, `capacidade`) | 201, 400, 401, 403, 409 |
| PUT | `/{id}` | ADMIN | Atualiza nome e capacidade | 200, 400, 401, 403, 404, 409 |
| PATCH | `/ativar/{id}` | ADMIN | Ativa a sala | 200, 401, 403, 404 |
| PATCH | `/desativar/{id}` | ADMIN | Desativa a sala | 200, 401, 403, 404 |

Todas as chamadas exigem o header `Authorization: Bearer <token>`.

## Segurança

Este serviço **não emite tokens**: ele só valida o JWT emitido pelo [usuarios-ms](https://github.com/pedrobuzolin/roomflow-usuarios-ms). A validação confere a assinatura (HS256 com o `JWT_SECRET`), o emissor (`usuarios-ms`) e a validade, e não consulta o usuarios-ms nem guarda sessão. A claim `perfil` vira a *role* `ROLE_USER` ou `ROLE_ADMIN`.

As regras dependem só do perfil e da rota, então ficam na `SecurityConfig`: as consultas (GET) pedem apenas autenticação, e todo o resto exige `ADMIN`. Sem token, ou com token inválido ou expirado, a resposta é 401. Com token válido de um `USER` em uma rota de ADMIN, 403. Os dois erros saem no formato `ProblemDetail`.

## Regras

- O nome da sala é único (409 se repetido) e a capacidade deve ser positiva.
- `GET /{id}` devolve **200** com o campo `ativa` verdadeiro ou falso. Consultar uma sala inativa não é erro. Quem recusa reservar uma sala inativa é o reservas-ms, com 400.
- Desativar uma sala não cancela as reservas futuras dela. O evento `SalaDesativada`, que o reservas-ms consumiria para isso, ainda não foi implementado.
- Erros seguem o padrão `ProblemDetail` (RFC 9457).

## Configuração

| Variável | Descrição | Obrigatória |
|---|---|---|
| `DB_HOST` | Host e porta do PostgreSQL (execução fora do Docker, ex.: `localhost:5434`) | Fora do Docker |
| `DB_USER`, `DB_PASSWORD` | Credenciais do banco | Sim |
| `JWT_SECRET` | Segredo de validação, com no mínimo 32 caracteres. **Igual ao do usuarios-ms**, que assina os tokens | Sim |

## Como rodar isoladamente

Defina as variáveis de ambiente do sistema (o Docker Compose as lê do terminal em que roda) e suba o serviço. No Windows, com PowerShell:

```powershell
setx DB_USER "roomflow"
setx DB_PASSWORD "troque-esta-senha"
setx JWT_SECRET "troque-por-um-segredo-com-no-minimo-32-caracteres"
```

O `setx` só vale para terminais abertos **depois** dele: feche e abra o PowerShell. Em Linux e macOS, use `export NOME=valor` no terminal atual. Depois:

```bash
docker compose up --build
```

O compose sobe a aplicação e o banco (porta 5434 no host). Para obter um token e chamar a API, suba também o usuarios-ms com o mesmo `JWT_SECRET`. Para rodar pela IDE, reinicie-a depois de definir as variáveis (ela só lê o ambiente ao abrir) e acrescente `DB_HOST=localhost:5434` na configuração de execução do serviço, porque cada serviço usa uma porta de banco diferente.

## Testes

```bash
./mvnw test      # 39 testes unitários e de controller (sem Docker)
./mvnw verify    # inclui os 3 testes de integração (precisa do Docker aberto)
```

O CI no GitHub Actions roda `mvn verify` a cada push, com os testes unitários e os de integração.

Os testes de controller usam tokens simulados (`jwt()` do `spring-security-test`).

O `SalaRepositoryIT` roda contra um PostgreSQL real (Testcontainers). Ele valida as migrations do Flyway contra o mapeamento do Hibernate, a consulta de salas ativas ordenadas por nome e a unicidade do nome da sala. A configuração dos testes de integração fica em `src/test/resources/application-integration.properties`.
