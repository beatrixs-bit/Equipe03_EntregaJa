# ADR 0002 — Módulos só se falam por interface

**Situação:** aceita
**Data:** 10/12/2026

## Contexto

O módulo de pedido precisa do catálogo (para baixar o estoque) e do pagamento (para cobrar). Se o `PedidoService` usar direto o `ProdutoRepository` ou uma classe concreta de pagamento, os módulos ficam amarrados e não dá mais para separar nenhum deles.

## Decisão

- O pedido conhece o catálogo apenas pela interface `CatalogoFachada`.
- O pedido conhece o pagamento apenas pela interface `GatewayPagamento`.
- O pedido guarda uma **cópia** do nome e do preço do produto em `ItemPedido`, em vez de uma referência à entidade `Produto`.

## Alternativas consideradas

- **Acesso direto ao repositório do outro módulo.** Menos classes, mas cria dependência do pedido com as tabelas do catálogo.
- **Relacionamento JPA entre `ItemPedido` e `Produto`.** Parece natural, mas mistura os dois módulos no banco e faz o pedido antigo mudar quando o preço muda.

## Consequências

- **Ganho:** para transformar o pagamento em um serviço separado, basta criar outra classe que implemente `GatewayPagamento` chamando o serviço por REST. O `PedidoService` não muda.
- **Ganho:** nos testes, é fácil trocar o gateway por um simulado.
- **Custo:** mais interfaces e mais um objeto de transporte (`ProdutoResumo`).
- **Custo:** o preço copiado no pedido pode ficar diferente do preço atual do catálogo. Aqui isso é o comportamento desejado.
