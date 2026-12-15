package br.edu.ifpa.entregaja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.edu.ifpa.entregaja.catalogo.dominio.Categoria;
import br.edu.ifpa.entregaja.catalogo.dominio.Produto;
import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;
import br.edu.ifpa.entregaja.pedido.dominio.ItemPedido;
import br.edu.ifpa.entregaja.pedido.dominio.Pedido;
import br.edu.ifpa.entregaja.pedido.dominio.StatusPedido;

class PedidoTest {

    private Pedido pedidoNovo() {
        Produto produto = new Produto(
                "Tapioca",
                "com queijo",
                java.math.BigDecimal.valueOf(12.00),
                10,
                new Categoria("Lanches"));

        ItemPedido item = new ItemPedido(produto.getId(), 2,
                java.math.BigDecimal.valueOf(12.00));

        return new Pedido(
                "Maria",
                "Rua A",
                List.of(item));
    }

    @Test
    void pedidoNovoPodeSerCancelado() {
        Pedido pedido = pedidoNovo();

        pedido.cancelar();

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CANCELADO);
    }

    @Test
    void pedidoJaCanceladoNaoPodeSerCanceladoDeNovo() {
        Pedido pedido = pedidoNovo();

        pedido.cancelar();

        assertThatThrownBy(() -> pedido.cancelar())
                .isInstanceOf(RegraDeNegocioException.class);

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CANCELADO);
    }
}