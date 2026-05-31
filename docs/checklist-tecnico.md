# Checklist técnico do projeto

## Funcionalidades

- [ ] Cadastro de contas
- [ ] Listagem de contas
- [ ] Busca de conta por ID
- [ ] Transferência entre contas
- [ ] Consulta de movimentações por conta
- [ ] Registro de notificações após transferência

## Regras de negócio

- [ ] Não permitir saldo inicial negativo
- [ ] Não permitir transferência com valor menor ou igual a zero
- [ ] Não permitir transferência para a mesma conta
- [ ] Validar existência da conta de origem
- [ ] Validar existência da conta de destino
- [ ] Validar saldo suficiente
- [ ] Registrar débito na conta de origem
- [ ] Registrar crédito na conta de destino
- [ ] Garantir atomicidade da operação

## Requisitos técnicos

- [ ] Usar BigDecimal para valores monetários
- [ ] Usar DTOs para entrada e saída
- [ ] Usar Bean Validation
- [ ] Usar tratamento global de exceções
- [ ] Usar Swagger/OpenAPI
- [ ] Criar testes unitários
- [ ] Criar teste de concorrência
- [ ] Documentar decisões no README