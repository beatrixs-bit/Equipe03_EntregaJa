package br.edu.ifpa.entregaja.pagamento;

public record ResultadoPagamento(boolean aprovado, String codigoAutorizacao, String motivo) {
}
