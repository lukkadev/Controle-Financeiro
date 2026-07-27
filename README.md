# Controle Financeiro

API REST para controle financeiro pessoal, em Spring Boot 3 / Java 21. Autenticação via JWT, persistência em PostgreSQL, e um dashboard estático (HTML/JS + Chart.js) consumindo a API. Cada usuário só enxerga os próprios dados — isolamento aplicado em todas as queries.

Arquitetura em camadas (controller/service/repository), DTOs de entrada e saída separados, mapeamento via MapStruct, exceptions customizadas com handler global, e documentação OpenAPI gerada automaticamente.

## Stack

- **Backend**: Java 21, Spring Boot 3.3, Spring Data JPA, Spring Security, JWT (jjwt), Bean Validation, MapStruct, Lombok
- **Banco**: PostgreSQL 16
- **Docs**: springdoc-openapi (Swagger UI)
- **Frontend**: HTML/CSS/JS + Bootstrap 5 + Chart.js (estático, sem build step)
- **Infra**: Docker / Docker Compose

## Estrutura

```
src/main/java/com/financas/controle
├── config          # Swagger/OpenAPI
├── controller       # Endpoints REST
├── dto
│   ├── requisicao   # DTOs de entrada (com Bean Validation)
│   └── resposta      # DTOs de saída
├── entity           # Entidades JPA
├── exception         # Exceptions + @RestControllerAdvice
├── mapper            # Entidade <-> DTO (MapStruct)
├── repository        # Spring Data JPA
├── security          # Filtro JWT, UserDetails, config do Spring Security
└── service            # Regras de negócio
```

## Modelo de dados

| Entidade | Campos principais |
|---|---|
| Usuario | id, nome, email, senha (hash) |
| Categoria | id, nome, tipo (RECEITA/DESPESA), cor, usuario |
| Receita | id, descricao, valor, data, categoria, usuario |
| Despesa | id, descricao, valor, data, categoria, usuario |
| MetaFinanceira | id, descricao, valorMeta, valorAtual, dataInicial, dataFinal, usuario |

Scripts em [`src/main/resources/db`](src/main/resources/db):
- `01_schema.sql` — schema de referência (o Hibernate já cria tudo via `ddl-auto: update`, isso aqui é só documentação/DDL manual)
- `02_dados_exemplo.sql` — seed opcional com usuário demo

## Rodando

### Docker Compose

```bash
docker compose up --build
```

Sobe Postgres + aplicação. Depois disso:

- App: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html

```bash
docker compose down
```

### Local (Maven)

Precisa de Java 21, Maven e um Postgres rodando.

```sql
CREATE DATABASE controle_financeiro;
```

```bash
export BANCO_URL=jdbc:postgresql://localhost:5432/controle_financeiro
export BANCO_USUARIO=postgres
export BANCO_SENHA=postgres
export JWT_SEGREDO=troque-por-um-segredo-com-32-chars-no-minimo

mvn spring-boot:run
```

Tabelas sobem sozinhas na primeira execução (`ddl-auto: update`).

### Conta demo

Se você rodar o `02_dados_exemplo.sql`:

```
email: demo@financas.com
senha: senha123
```

Sem isso, cria conta pela própria tela de login.

## Endpoints

Tudo exige `Authorization: Bearer <token>`, exceto login e registro.

| Recurso | Rota | Descrição |
|---|---|---|
| Auth | `POST /api/autenticacao/login` | login, retorna token |
| Usuários | `POST /api/usuarios` | registro (público) |
| | `GET/PUT/DELETE /api/usuarios/perfil` | perfil do usuário logado |
| Categorias | `GET/POST /api/categorias` | listar / criar |
| | `PUT/DELETE /api/categorias/{id}` | editar / excluir |
| Receitas | `GET/POST /api/receitas` | listar / criar |
| | `PUT/DELETE /api/receitas/{id}` | editar / excluir |
| Despesas | `GET/POST /api/despesas` | listar / criar |
| | `PUT/DELETE /api/despesas/{id}` | editar / excluir |
| Metas | `GET/POST /api/metas` | listar / criar |
| | `PUT/DELETE /api/metas/{id}` | editar / excluir |
| Dashboard | `GET /api/dashboard/resumo` | cards de resumo |
| | `GET /api/dashboard/graficos` | dados pros gráficos |
| | `GET /api/dashboard/relatorio-mensal` | relatório de um mês específico |

```bash
# registro
curl -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria","email":"maria@email.com","senha":"senha123"}'

# login
curl -X POST http://localhost:8080/api/autenticacao/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@email.com","senha":"senha123"}'

# criar despesa (com o token do login)
curl -X POST http://localhost:8080/api/despesas \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"descricao":"Mercado","valor":250.90,"data":"2026-01-15","categoriaId":1}'
```

## Regras de negócio

- Valor de receita/despesa tem que ser > 0
- Toda receita/despesa exige categoria do tipo correspondente
- Saldo = soma(receitas) - soma(despesas), calculado on-the-fly
- Progresso da meta = valorAtual / valorMeta
- Todo acesso é escopado por usuário (sem exceção — inclusive nas queries de relatório)

## Segurança

- Senha nunca volta na resposta da API, hash com BCrypt
- Sessão stateless, token JWT
- Autorização por usuário em toda operação de leitura/escrita
- Validação de entrada com Bean Validation, erros padronizados via `@RestControllerAdvice`