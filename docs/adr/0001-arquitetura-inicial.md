# ADR 0001 - Arquitetura inicial da API

## Status

Aceita

## Contexto

O projeto consiste em uma API REST simplificada para um banco digital, com foco em transferência de valores entre contas, consulta de movimentações financeiras e envio de notificações.

Como o domínio envolve movimentação financeira, a aplicação precisa garantir consistência transacional, tratamento adequado de erros e controle de concorrência.

## Decisão

A aplicação será construída com Java e Spring Boot, utilizando uma arquitetura em camadas e separação por domínio.

A estrutura prevista será organizada em módulos como:

- account
- transfer
- transaction
- notification
- exception
- config

Cada domínio terá suas próprias entidades, DTOs, serviços, repositórios e controllers quando necessário.

A transferência de valores será executada dentro de uma transação atômica. Para evitar inconsistências em cenários concorrentes, será adotada uma estratégia explícita de controle de concorrência, como lock pessimista ou lock otimista.

## Consequências

Essa abordagem melhora:

- Clareza da estrutura
- Testabilidade
- Separação de responsabilidades
- Manutenção futura
- Segurança em operações concorrentes

Como ponto de atenção, o controle de concorrência precisa ser validado por testes automatizados, especialmente em cenários de múltiplas transferências simultâneas.