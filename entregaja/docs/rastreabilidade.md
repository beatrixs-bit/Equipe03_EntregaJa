# Matriz de rastreabilidade

Caminhos de classes relativos a `entregaja/src/main/java/br/edu/ifpa/entregaja/`, exceto `CobrancaController`, que está em `pagamento-service/`. Testes em `entregaja/src/test/java/br/edu/ifpa/entregaja/`.

| Requisito | Decisão | Onde está no código | Como se verifica |
|-----------|---------|---------------------|------------------|
| Não vender item sem estoque | Estoque e pedido na mesma transação ([ADR 0005](adr/0005-estoque-e-pedido-na-mesma-transacao.md)) | `PedidoService.criar`, `Produto.baixarEstoque` | `PedidoApiTest.semEstoqueResponde422ENaoGravaNada`; `ProdutoTest.recusaVenderMaisDoQueTemEmEstoque` |
| Não cobrar duas vezes | Chave de idempotência no pedido e no serviço de pagamento ([ADR 0004](adr/0004-idempotencia-no-pagamento.md)) | `PedidoService.pagar`, `Pedido.registrarPagamento`, `CobrancaController.cobrar` (`computeIfAbsent`) | `MissoesTest.missao2_mesmaChaveNaoCobraDuasVezes`; `MissoesTest.missao2_pedidoJaPagoNaoAceitaOutroPagamento` |
| Falha no pagamento não derruba o catálogo | Pagamento extraído em serviço, com timeouts ([ADR 0003](adr/0003-separar-pagamento-em-servico.md)) | `GatewayPagamentoHttp` (timeouts de 2 s e 3 s, `catch RestClientException`), `@Profile("servicos")` | Demonstração manual derrubando o `pagamento-service` (sem teste automatizado) |
| Pagamento recusado não altera o pedido | Regra no serviço: só registra o pagamento se o gateway aprovar | `PedidoService.pagar` | `MissoesTest.missao2_formaRecusadaPeloGatewayMantemOPedidoAguardando` |
| Cancelar devolve os itens ao estoque | Regra no domínio; devolução na mesma transação ([ADR 0005](adr/0005-estoque-e-pedido-na-mesma-transacao.md)) | `Pedido.cancelar`, `PedidoService.cancelar`, `CatalogoFachada.reporEstoque` | `MissoesTest.missao1_cancelarDevolveOsItensAoEstoque`; `MissoesTest.missao1_naoCancelaDuasVezes`; `PedidoTest` |
| A entrega só avança um passo por vez | Transições válidas no domínio | `Pedido.avancarPara`, `PedidoService.mudarStatus` | `MissoesTest.missao3_entregaSegueAOrdemAteEntregue`; `missao3_naoPulaEtapa`; `missao3_pedidoNaoPagoNaoEntraEmPreparo`; `missao3_pedidoEmRotaNaoPodeSerCancelado` |
| Dados inválidos são barrados antes do serviço | Validação no DTO (400); regra de negócio responde 422 | `NovoPedidoDTO` (`@Valid` no `PedidoController`), `TratadorDeErros` | `PedidoApiTest.pedidoSemItensResponde400`; `MissoesTest.missao2_semChaveDeIdempotenciaResponde400`; `missao3_statusQueNaoExisteResponde400` |
| Módulos não acessam as tabelas uns dos outros | Módulos só se falam por interface ([ADR 0002](adr/0002-modulos-se-falam-por-interface.md)) | `CatalogoFachada`, `GatewayPagamento`; `PedidoService` só importa `PedidoRepository` | Revisão dos `import` do `PedidoService` |
