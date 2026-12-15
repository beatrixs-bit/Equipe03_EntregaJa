package br.edu.ifpa.entregaja.pedido.aplicacao;

import br.edu.ifpa.entregaja.pedido.dominio.StatusPedido;
import jakarta.validation.constraints.NotNull;

/** Corpo do PATCH /api/pedidos/{id}/status. */
public record MudancaStatusDTO(@NotNull(message = "Informe o novo status.") StatusPedido status) {
}
