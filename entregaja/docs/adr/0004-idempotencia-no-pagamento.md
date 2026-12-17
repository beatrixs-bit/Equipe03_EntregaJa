# ADR 0004 — Idempotência no pagamento: onde guardar a chave

**Situação:** aceita
**Data:** 17/12/2026
**Equipe:** Ana Beatriz da Silva, Enzo Hoshino, Gustavo Modestro e Pedro Cruz

## Contexto

Se o cliente clica em Pagar e a conexão oscila, o aplicativo reenvia a requisição, e sem cuidado o cliente é cobrado duas vezes. Com o pagamento em outro serviço (ADR 0003), a repetição também pode acontecer entre os dois sistemas, por exemplo quando o `entregaja` desiste por timeout e tenta de novo. É preciso decidir onde a chave `Idempotency-Key` é verificada e guardada.

## Decisão

A chave é tratada em duas camadas, cada uma protegendo um ponto diferente:

1. **No `entregaja`, guardada no pedido** (`Pedido.chavePagamento`, gravada por `Pedido.registrarPagamento`). Em `PedidoService.pagar`, a comparação `chaveIdempotencia.equals(pedido.getChavePagamento())` vem **antes** da verificação do status: se a chave já foi usada naquele pedido, devolve o pedido como está (200) sem chamar o gateway.
2. **No `pagamento-service`, guardada em memória** (`ConcurrentHashMap` com `computeIfAbsent` em `CobrancaController`). A mesma chave enviada duas vezes devolve o mesmo resultado sem nova cobrança, mesmo que a primeira resposta tenha se perdido na rede.

A ordem "chave antes do status" é necessária: se o status fosse verificado primeiro, a repetição legítima de um pagamento já feito cairia em "pedido não está aguardando pagamento" e receberia 422, em vez do 200 esperado.

## Alternativas consideradas

- **Guardar a chave só no `entregaja`.** Cobre o clique repetido do cliente, mas não a repetição entre os serviços: se o `entregaja` não gravar o resultado (timeout depois de a cobrança ter sido feita), a nova tentativa cobraria de novo.
- **Guardar a chave só no `pagamento-service`.** Cobre a rede entre os serviços, mas o `entregaja` chamaria o serviço a cada repetição, dependendo dele para algo que já sabe.
- **Tabela de chaves em banco compartilhado.** Persistente, mas obriga os dois sistemas a dividir um banco, o que contraria o isolamento buscado no ADR 0003.

## Consequências

- **Ganho:** cobertura nos dois pontos de risco: o cliente que repete a requisição e a rede entre os serviços.
- **Ganho:** no `entregaja`, a chave é persistida na mesma transação do pedido; implementação simples, sem infraestrutura nova.
- **Custo:** o mapa do `pagamento-service` é **em memória**. Ao reiniciar o serviço, as chaves se perdem, e uma repetição feita depois do reinício seria tratada como nova. Em produção seria preciso armazenamento persistente.
- **Custo:** o mapa cresce sem limite e não tem expiração das chaves.
- **Custo:** o pedido guarda uma única chave: um novo pagamento do mesmo pedido com outra chave recebe 422 (pedido já pago), como pede a Missão 2.
- **Como verificar:** `MissoesTest.missao2_mesmaChaveNaoCobraDuasVezes` (confere pelo contador do gateway simulado que a segunda requisição não cobra) e `MissoesTest.missao2_pedidoJaPagoNaoAceitaOutroPagamento`. A camada do `pagamento-service` não tem teste automatizado; pode ser demonstrada enviando duas vezes `POST /cobrancas` com a mesma chave e comparando o `codigoAutorizacao`, que deve ser igual.
