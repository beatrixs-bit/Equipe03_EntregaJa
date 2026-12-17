[README.md](https://github.com/user-attachments/files/36512984/README.md)
# EntregaJá

Marketplace de bairro com entrega: catálogo, fechamento de pedido com baixa de estoque, cancelamento, pagamento sem cobrança duplicada e acompanhamento da entrega. O pagamento roda como um serviço separado (`pagamento-service`).

Projeto da disciplina **Desenvolvimento de Aplicações Multicamadas** — IFPA, 2026.2, turma da tarde (C795TK). Professor: Marcio Goes do Nascimento.

## Equipe 03

- Ana Beatriz da Silva
- Enzo Hoshino
- Gustavo Modestro
- Pedro Cruz

## Arquitetura

Monólito modular (`entregaja`) dividido em módulos de negócio (`catalogo`, `pedido`, `pagamento`, `compartilhado`) e, dentro de cada módulo, em camadas (`web` → `aplicacao` → `dominio`; `aplicacao` → `persistencia`). O pagamento foi extraído para um segundo sistema, o `pagamento-service`, chamado por REST (Caminho A do Projeto Final).

![Diagrama C4 de contêineres](entregaja/docs/c4-containers.png)

| Documento | Conteúdo |
|-----------|----------|
| [Diagrama C4 de contêineres](entregaja/docs/c4-containers.png) | Sistema depois da extração do pagamento |
| [ADR 0001](entregaja/docs/adr/0001-monolito-modular.md) | Começar como monólito modular |
| [ADR 0002](entregaja/docs/adr/0002-modulos-se-falam-por-interface.md) | Módulos só se falam por interface |
| [ADR 0003](entregaja/docs/adr/0003-separar-pagamento-em-servico.md) | Separar o pagamento em um serviço |
| [ADR 0004](entregaja/docs/adr/0004-idempotencia-no-pagamento.md) | Idempotência no pagamento: onde guardar a chave |
| [ADR 0005](entregaja/docs/adr/0005-estoque-e-pedido-na-mesma-transacao.md) | Estoque e pedido na mesma transação |
| [Matriz de rastreabilidade](entregaja/docs/rastreabilidade.md) | Requisito → decisão → código → verificação |

## Estrutura do repositório

```
.
├── entregaja/            monólito modular (porta 8080, Spring Boot 3.5)
│   ├── src/
│   └── docs/             ADRs, diagrama C4, matriz de rastreabilidade, api.http
├── pagamento-service/    serviço de pagamento (porta 8081, Spring Boot 4.2)
└── README.md
```

## Como rodar

Requisitos: Git e um navegador. O Maven Wrapper (`mvnw`) baixa o Maven sozinho.

| Projeto | JDK mínimo |
|---------|-----------|
| `entregaja` | 17 |
| `pagamento-service` | **21** (definido no `pom.xml`) |

### Modo monólito (padrão)

Na pasta `entregaja`:

```bash
# Windows
.\mvnw spring-boot:run
# Linux ou Mac
./mvnw spring-boot:run
```

Quando aparecer `Started EntregaJaApplication`, abra <http://localhost:8080>. Nesse modo vale o `GatewayPagamentoSimulado`, dentro do próprio sistema.

### Modo serviços (pagamento separado)

Um terminal em cada pasta:

```bash
# pasta pagamento-service (porta 8081)
.\mvnw spring-boot:run

# pasta entregaja (porta 8080)
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=servicos"
```

Nesse modo vale o `GatewayPagamentoHttp`, que chama `http://localhost:8081/cobrancas`. O endereço pode ser trocado pela propriedade `pagamento.url`.

### Testes

Na pasta `entregaja`:

```bash
.\mvnw test
```

Os testes rodam no perfil padrão (pagamento simulado), sem precisar do `pagamento-service`.

### Outros endereços (com o `entregaja` rodando)

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- Console do H2: <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:entregaja`, usuário `sa`, senha em branco)
- Requisições prontas: `entregaja/docs/api.http`

O banco é em memória: ao reiniciar, os pedidos somem e o estoque volta ao inicial.

## O que foi implementado

| Item | Descrição | Onde |
|------|-----------|------|
| Catálogo e fechamento de pedido | Busca, filtro por categoria, baixa de estoque (código base) | `catalogo/`, `PedidoService.criar` |
| Missão 1 | `POST /api/pedidos/{id}/cancelamento`: cancela pedido `AGUARDANDO_PAGAMENTO` ou `PAGO` e devolve o estoque | `Pedido.cancelar`, `PedidoService.cancelar` |
| Missão 2 | `POST /api/pedidos/{id}/pagamento` com `Idempotency-Key`: pagamento sem cobrança duplicada | `Pedido.registrarPagamento`, `PedidoService.pagar` |
| Missão 3 | `PATCH /api/pedidos/{id}/status`: `PAGO → EM_PREPARO → EM_ROTA → ENTREGUE` | `Pedido.avancarPara`, `PedidoService.mudarStatus` |
| Projeto Final (Caminho A) | `pagamento-service` com `POST /cobrancas`, adaptador `GatewayPagamentoHttp` (timeouts de 2 s e 3 s) e perfil `servicos` | `pagamento-service/`, `pagamento/GatewayPagamentoHttp.java` |

## Códigos HTTP usados

| Código | Quando |
|--------|--------|
| 200 | Cancelamento, pagamento (inclusive repetido com a mesma chave) e mudança de status |
| 201 | Pedido criado |
| 400 | Dados incompletos ou inválidos: validação do DTO, cabeçalho `Idempotency-Key` ausente, status inexistente |
| 404 | Pedido ou produto não encontrado |
| 422 | Dados válidos, mas uma regra de negócio impede: sem estoque, cancelar pedido em preparo, pagar pedido já pago com outra chave, forma de pagamento recusada, serviço de pagamento indisponível |

## Tecnologias

Java, Spring Boot (Web, Data JPA, Validation), H2 em memória, Maven. `entregaja` em Spring Boot 3.5.16; `pagamento-service` em Spring Boot 4.2.0.
