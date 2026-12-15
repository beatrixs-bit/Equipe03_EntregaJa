package br.edu.ifpa.entregaja.pedido.aplicacao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifpa.entregaja.pedido.dominio.Pedido;
import br.edu.ifpa.entregaja.pedido.dominio.StatusPedido;

/** O que a API devolve sobre um pedido. */
public record PedidoDTO(Long id, String clienteNome, String enderecoEntrega, StatusPedido status,
        LocalDateTime criadoEm, String formaPagamento, List<Item> itens, BigDecimal total) {

    public record Item(Long produtoId, String nomeProduto, BigDecimal precoUnitario, int quantidade,
            BigDecimal subtotal) {
    }

    public static PedidoDTO de(Pedido p) {
        List<Item> itens = p.getItens().stream()
                .map(i -> new Item(i.getProdutoId(), i.getNomeProduto(), i.getPrecoUnitario(), i.getQuantidade(),
                        i.getSubtotal()))
                .toList();
        return new PedidoDTO(p.getId(), p.getClienteNome(), p.getEnderecoEntrega(), p.getStatus(),
                p.getCriadoEm(), p.getFormaPagamento(), itens, p.getTotal());
    }
}
