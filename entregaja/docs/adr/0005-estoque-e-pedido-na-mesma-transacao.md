# ADR 0005 — Estoque e pedido na mesma transação

**Situação:** aceita
**Data:** 17/12/2026
**Equipe:** Ana Beatriz da Silva, Enzo Hoshino, Gustavo Modestro e Pedro Cruz

## Contexto

Ao fechar um pedido, o sistema baixa o estoque de cada item e grava o pedido. Se o estoque de um item não for suficiente, o pedido não pode existir e os itens já baixados não podem ficar descontados. O mesmo vale para o cancelamento: a mudança de status e a devolução dos itens ao estoque precisam acontecer juntas.

## Decisão

`PedidoService.criar` e `PedidoService.cancelar` são `@Transactional` e falam com o catálogo pela interface `CatalogoFachada`, no **mesmo banco e na mesma transação**. A regra "não baixar abaixo de zero" fica em `Produto.baixarEstoque` (domínio), que lança `RegraDeNegocioException`; o `TratadorDeErros` a converte em 422. Qualquer falha desfaz tudo.

Exemplo da Parte 3 do roteiro: um pedido com 1 Arroz e 5 Vatapá (só existem 3) responde 422 e o estoque do arroz não muda.

## Alternativas consideradas

- **Consistência eventual (baixar o estoque por evento, depois do pedido).** Permitiria separar catálogo e pedido, mas exige tratar a venda do que não existe: compensações, reprocessamento e estados intermediários na tela. Não foi escolhida: complexidade desproporcional ao tamanho do sistema.
- **Reservar o estoque e confirmar depois (saga).** Mais robusta em sistemas distribuídos, mas exige mais estados e passos de compensação. Não foi escolhida pelo mesmo motivo.

## Consequências

- **Ganho:** consistência forte: ou grava tudo, ou não grava nada. Nunca se vende item sem estoque.
- **Ganho:** código simples de entender e testar.
- **Custo:** catálogo e pedido precisam compartilhar banco e processo, o que impede separá-los em serviços sem rever esta decisão. É um dos motivos de o pagamento, e não o catálogo, ter sido o módulo extraído (ADR 0003).
- **Custo:** transações mais longas seguram bloqueios no banco por mais tempo sob alta concorrência.
- **Como verificar:** `PedidoApiTest.semEstoqueResponde422ENaoGravaNada`, `PedidoApiTest.fechaPedidoEBaixaOEstoque`, `ProdutoTest.recusaVenderMaisDoQueTemEmEstoque` e `MissoesTest.missao1_cancelarDevolveOsItensAoEstoque`.
