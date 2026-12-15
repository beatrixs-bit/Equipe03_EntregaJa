package br.edu.ifpa.entregaja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;
import br.edu.ifpa.entregaja.pedido.dominio.Pedido;
import br.edu.ifpa.entregaja.pedido.dominio.StatusPedido;

class PedidoTest {

    private Pedido pedidoNovo() {
        Pedido pedido = new Pedido("Maria", "Rua A, 123");
        pedido.adicionarItem(1L, "Tapioca", new BigDecimal("12.00"), 2);
        return pedido;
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