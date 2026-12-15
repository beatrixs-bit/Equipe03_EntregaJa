package br.edu.ifpa.entregaja.pedido.aplicacao;

import jakarta.validation.constraints.NotBlank;

/** Corpo do POST /api/pedidos/{id}/pagamento. Formas aceitas pelo gateway simulado: PIX e CARTAO. */
public record PagamentoDTO(@NotBlank(message = "Informe a forma de pagamento.") String forma) {
}
