package br.edu.ifpa.entregaja.pagamento;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

/**
 * Faz de conta que e a operadora de pagamento.
 * Aprova PIX e CARTAO; recusa qualquer outra forma.
 * Conta quantas cobrancas foram feitas, para os testes conferirem
 * que a mesma compra não foi cobrada duas vezes.
 */
@Component
@Profile("!servicos")
public class GatewayPagamentoSimulado implements GatewayPagamento {

    private static final Set<String> FORMAS_ACEITAS = Set.of("PIX", "CARTAO");

    private final AtomicInteger cobrancas = new AtomicInteger();

    @Override
    public ResultadoPagamento cobrar(String chaveIdempotencia, BigDecimal valor, String forma) {
        if (forma == null || !FORMAS_ACEITAS.contains(forma.toUpperCase())) {
            return new ResultadoPagamento(false, null, "Forma de pagamento não aceita: " + forma);
        }
        cobrancas.incrementAndGet();
        return new ResultadoPagamento(true, UUID.randomUUID().toString().substring(0, 8), null);
    }

    public int totalDeCobrancas() {
        return cobrancas.get();
    }
}
