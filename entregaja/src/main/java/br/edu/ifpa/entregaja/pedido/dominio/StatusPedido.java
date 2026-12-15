package br.edu.ifpa.entregaja.pedido.dominio;

/**
 * Caminho normal de um pedido:
 * AGUARDANDO_PAGAMENTO -> PAGO -> EM_PREPARO -> EM_ROTA -> ENTREGUE
 * CANCELADO fica fora do caminho.
 */
public enum StatusPedido {
    AGUARDANDO_PAGAMENTO,
    PAGO,
    EM_PREPARO,
    EM_ROTA,
    ENTREGUE,
    CANCELADO
}
