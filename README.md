# Digital Bank API

API REST simplificada para um banco digital, desenvolvida em Java com Spring Boot.

O objetivo do projeto é permitir a gestão de contas, transferência de valores entre contas, consulta de movimentações financeiras e envio de notificações após transferências concluídas com sucesso.

## Objetivos técnicos

Este projeto foi estruturado para demonstrar boas práticas de desenvolvimento backend, incluindo:

- Arquitetura em camadas
- Separação por domínio
- Uso de DTOs
- Validações de entrada
- Tratamento global de exceções
- Transações atômicas
- Controle de concorrência em operações financeiras
- Testes automatizados
- Documentação com Swagger/OpenAPI

## Stack prevista

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- H2 Database
- Maven
- JUnit 5
- Mockito
- Swagger/OpenAPI

## Status

Projeto em fase inicial de estruturação.

## Decisões técnicas

As principais decisões arquiteturais serão documentadas em `docs/adr`.