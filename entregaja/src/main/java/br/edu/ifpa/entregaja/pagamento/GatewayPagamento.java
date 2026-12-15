package br.edu.ifpa.entregaja.pagamento;

import java.math.BigDecimal;

/**
 * Contrato com o serviço de pagamento.
 *
 * Hoje a implementacao e uma classe dentro do monolito (GatewayPagamentoSimulado).
 * No Projeto Final, esta e a melhor candidata a virar um serviço separado:
 * basta criar outra implementacao desta interface que chame o serviço por REST.
 */
public interface GatewayPagamento {

    ResultadoPagamento cobrar(String chaveIdempotencia, BigDecimal valor, String forma);
}
