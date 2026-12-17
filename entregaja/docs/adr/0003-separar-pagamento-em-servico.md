# ADR 0003 — Separar o pagamento em um serviço

**Situação:** aceita
**Data:** 17/12/2026
**Equipe:** Ana Beatriz da Silva, Enzo Hoshino, Gustavo Modestro e Pedro Cruz

## Contexto

O EntregaJá nasceu como monólito modular (ADR 0001) e os módulos já se falam por interface (ADR 0002). O pagamento depende de uma operadora externa, que pode ficar lenta ou cair. Um requisito do sistema é que **falha no pagamento não pode derrubar o catálogo**. Dentro do mesmo processo, uma chamada lenta à operadora ocupa as mesmas threads que atendem o catálogo.

## Decisão

Extrair o pagamento para um segundo sistema, o `pagamento-service` (porta 8081), com a rota `POST /cobrancas`. No `entregaja`, a interface `GatewayPagamento` ganhou a implementação `GatewayPagamentoHttp`, ativa no perfil `servicos`; o `GatewayPagamentoSimulado` continua valendo no perfil padrão e nos testes (`@Profile("!servicos")`). A chamada tem timeout de 2 s para conectar e 3 s para ler a resposta. Se falhar, o adaptador devolve "não aprovado" com a mensagem *Serviço de pagamento indisponível*, o `PedidoService` responde 422 e o pedido continua `AGUARDANDO_PAGAMENTO`.

## Alternativas consideradas

- **Manter o pagamento no monólito.** Mais simples de rodar e depurar, sem rede entre as partes. Não foi escolhida porque uma lentidão da operadora afetaria o sistema inteiro, e o requisito de isolamento não seria atendido.
- **Extrair o catálogo em vez do pagamento.** O catálogo não tem dependência externa instável, e o fechamento do pedido precisa baixar o estoque na mesma transação (ADR 0005). Separá-lo quebraria essa consistência forte.

## Consequências

- **Ganho:** a falha ou lentidão do pagamento fica isolada; catálogo e fechamento de pedidos continuam funcionando.
- **Ganho:** o `PedidoService` não mudou, porque a fronteira já era uma interface (ADR 0002). Só entrou uma nova implementação de `GatewayPagamento`.
- **Ganho:** o pagamento pode ser evoluído e escalado de forma independente.
- **Custo:** aparece uma rede entre os dois sistemas, com latência, timeouts e falhas parciais que antes não existiam.
- **Custo:** dois sistemas para subir e configurar (o `pagamento-service` ainda exige JDK 21).
- **Custo:** a cobrança duplicada passa a exigir cuidado explícito (ADR 0004). Se o serviço responder depois do timeout, o `entregaja` já terá desistido; o pedido segue `AGUARDANDO_PAGAMENTO` e o cliente pode tentar de novo.
- **Limite atual:** no `pagamento-service` a decisão de aprovar (PIX ou CARTAO) é simulada; não há chamada real a uma operadora.
- **Como verificar:** demonstração com os dois sistemas rodando no perfil `servicos`: pagar um pedido; derrubar o `pagamento-service` (Ctrl+C); mostrar que o catálogo e novos pedidos continuam funcionando, que o pagamento responde 422 em até 2 ou 3 segundos com a mensagem de indisponibilidade e que o pedido continua `AGUARDANDO_PAGAMENTO` e pode ser pago quando o serviço voltar. Não há teste automatizado para este perfil.
