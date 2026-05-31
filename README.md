# Digital Bank API

[![CI - Build e Testes](https://github.com/JosemarJR-Dev/digital-bank-api/actions/workflows/ci.yml/badge.svg)](https://github.com/JosemarJR-Dev/digital-bank-api/actions/workflows/ci.yml)

API REST para um banco digital simplificado com gestão de contas, transferências financeiras, movimentações e notificações pós-transferência.

## 1. Descrição

O projeto simula operações centrais de um banco digital:

- Cadastro e consulta de contas.
- Transferência de valores entre contas com garantia de atomicidade.
- Registro de débito e crédito para rastreabilidade financeira.
- Consulta de movimentações por conta.
- Envio de notificações somente após transferência concluída com sucesso.

## 2. Tecnologias Utilizadas

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- H2 Database (in-memory)
- Maven
- JUnit 5
- Mockito
- Swagger/OpenAPI (springdoc)

## Segurança

O projeto possui uma configuração base com Spring Security para centralizar as regras de segurança da aplicação.

Nesta versão do teste técnico, os endpoints da API estão liberados para facilitar a avaliação via Swagger, execução local e testes automatizados.

Também foram liberados explicitamente:

- Swagger/OpenAPI
- H2 Console
- Endpoints `/api/**`
- Health check

O H2 Console foi mantido acessível apenas para ambiente de desenvolvimento.

Em uma evolução para ambiente produtivo, a próxima etapa seria proteger os endpoints com autenticação JWT, controle de perfis, políticas de autorização e segregação de permissões por usuário/conta.

## 3. Como Rodar o Projeto

### Pré-requisitos

- Java 17+
- Maven 3.9+

### Comandos

```bash
mvn clean install
mvn spring-boot:run
```

### URLs

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Swagger alternativo: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console

### Conexão H2

- JDBC URL: `jdbc:h2:mem:digitalbankdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- User: `sa`
- Password: *(vazio)*

## 4. Dados Iniciais

Ao iniciar, a aplicação pré-carrega 3 contas:

- Ana Souza: `1000.00`
- Bruno Lima: `500.00`
- Carla Mendes: `2500.00`

## 5. Endpoints

### Contas

- `POST /api/accounts`
- `GET /api/accounts`
- `GET /api/accounts/{id}`
- `GET /api/accounts/{id}/transactions`

### Transferências

- `POST /api/transfers`
- `GET /api/transfers`
- `GET /api/transfers/{id}`

### Notificações

- `GET /api/notifications`

## 6. Exemplos de Uso (cURL)

### Criar conta

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "initialBalance": 1000.00
  }'
```

### Listar contas

```bash
curl http://localhost:8080/api/accounts
```

### Fazer transferência

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountId": 1,
    "toAccountId": 2,
    "amount": 150.00
  }'
```

### Consultar movimentações

```bash
curl http://localhost:8080/api/accounts/1/transactions
```

### Listar notificações

```bash
curl http://localhost:8080/api/notifications
```

## 7. Decisões de Arquitetura

- Separação por domínio (`account`, `transfer`, `transaction`, `notification`).
- Uso de DTOs para entrada/saída nos controllers.
- Regras de negócio centralizadas em serviços.
- Persistência isolada em repositórios JPA.
- Tratamento global de erros via `@RestControllerAdvice`.
- Operações financeiras com `BigDecimal`.
- Transferência transacional com `@Transactional`.
- Notificações disparadas por evento de domínio após commit.

## 8. Consistência e Concorrência

Estratégia escolhida: **lock pessimista** (`PESSIMISTIC_WRITE`) no carregamento das contas da transferência.

Medidas adotadas para evitar inconsistência:

- IDs das contas são ordenados antes do lock para reduzir risco de deadlock.
- As contas são bloqueadas na mesma transação da transferência.
- A validação de saldo ocorre dentro da transação.
- Débito e crédito são aplicados na mesma unidade transacional.
- Registros de movimentação (`DEBIT` e `CREDIT`) também são persistidos na mesma transação.
- Em qualquer falha, ocorre rollback e nenhum saldo é alterado.

## 9. Fluxo de Transferência

1. Valida payload (`from`, `to`, `amount`).
2. Valida regra de contas diferentes e valor positivo.
3. Bloqueia contas envolvidas com lock pessimista.
4. Valida existência das contas e saldo suficiente.
5. Aplica débito/crédito.
6. Persiste transferência com status `COMPLETED`.
7. Persiste movimentações de débito e crédito.
8. Publica evento de domínio de transferência concluída.
9. Listener com `@TransactionalEventListener(AFTER_COMMIT)` cria notificações.

## 10. Notificações

- Implementadas em tabela própria (`notifications`).
- Disparadas somente após commit bem-sucedido.
- Listener assíncrono (`@Async`) para não bloquear a resposta da API.

## 11. Tratamento de Erros

Respostas padronizadas com:

- `timestamp`
- `status`
- `error`
- `message`
- `path`

Casos tratados:

- Conta não encontrada.
- Transferência não encontrada.
- Saldo insuficiente.
- Valor inválido/regra de negócio.
- Erros de validação de request.
- Erro interno inesperado.

## 12. Testes

### Rodar testes

```bash
mvn test
```

### Cenários cobertos

- **Unitários (`TransferService`)**:
  - Transferência com sucesso.
  - Saldo insuficiente.
  - Conta de origem inexistente.
  - Conta de destino inexistente.
  - Valor inválido.
  - Transferência para mesma conta.
  - Registro de movimentações (débito/crédito).
  - Publicação de evento para notificação.
- **Integração concorrente**:
  - Múltiplas transferências simultâneas da mesma conta.
  - Garantia de não negativar saldo.
  - Garantia de não transferir acima do disponível.
  - Validação de consistência final de saldo e movimentações.

## 13. Melhorias Futuras

- Autenticação/autorização com JWT.
- Migração para PostgreSQL.
- Mensageria (RabbitMQ/Kafka) para notificações.
- Auditoria de operações.
- Observabilidade com Actuator + Prometheus + Grafana.
- Docker e Docker Compose.
