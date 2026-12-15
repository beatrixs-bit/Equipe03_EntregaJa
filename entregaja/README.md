# EntregaJá

Estudo de caso da disciplina de Desenvolvimento de Aplicações Multicamadas (IFPA, 2026.2, turma da tarde): um marketplace de bairro com entrega.

**Equipe:** (preencham com os nomes)

## Como rodar

```
.\mvnw spring-boot:run        (Windows)
./mvnw spring-boot:run        (Linux ou Mac)
```

Depois abram http://localhost:8080.

Testes: `.\mvnw test`

## Por onde começar

Leiam o arquivo **`ROTEIRO.md`**. Ele explica como o código está organizado, o que a equipe tem que fazer e como saber se está certo.

## O que já funciona

- Catálogo com busca e filtro por categoria
- Carrinho e fechamento de pedido, com baixa de estoque
- Consulta de pedidos

## O que a equipe vai fazer

- Missão 1 — cancelar pedido
- Missão 2 — pagamento sem cobrança duplicada
- Missão 3 — acompanhamento da entrega
- Projeto Final — separar o pagamento em um serviço

## Tecnologias

Java 17+, Spring Boot 3 (Web, Data JPA, Validation), banco H2 em memória, Maven.
