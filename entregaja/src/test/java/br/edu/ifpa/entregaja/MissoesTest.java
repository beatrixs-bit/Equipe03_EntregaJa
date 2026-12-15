package br.edu.ifpa.entregaja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import br.edu.ifpa.entregaja.pagamento.GatewayPagamentoSimulado;

/**
 * Testes das missões. Eles começam desligados (@Disabled).
 * Quando a equipe terminar uma missão, apaga a linha @Disabled dos testes dela e roda "mvn test".
 * A missão esta cumprida quando os testes dela passam.
 */
class MissoesTest extends ApiBaseTest {

    @Autowired
    private GatewayPagamentoSimulado gateway;

    private ResultActions pagar(long pedidoId, String chave, String forma) throws Exception {
        return api.perform(post("/api/pedidos/" + pedidoId + "/pagamento")
                .header("Idempotency-Key", chave)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"forma\": \"" + forma + "\"}"));
    }

    private ResultActions mudarStatus(long pedidoId, String status) throws Exception {
        return api.perform(patch("/api/pedidos/" + pedidoId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"" + status + "\"}"));
    }

    // ---------------------------------------------------------------- Missão 1

    @Disabled("Missão 1")
    @Test
    void missao1_cancelarDevolveOsItensAoEstoque() throws Exception {
        int antes = estoqueDe("Coxinha");
        long pedido = criarPedido("Coxinha", 4);
        assertThat(estoqueDe("Coxinha")).isEqualTo(antes - 4);

        api.perform(post("/api/pedidos/" + pedido + "/cancelamento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));

        assertThat(estoqueDe("Coxinha")).isEqualTo(antes);
    }

    @Disabled("Missão 1")
    @Test
    void missao1_naoCancelaDuasVezes() throws Exception {
        int antes = estoqueDe("Tucupi");
        long pedido = criarPedido("Tucupi", 1);
        api.perform(post("/api/pedidos/" + pedido + "/cancelamento")).andExpect(status().isOk());

        api.perform(post("/api/pedidos/" + pedido + "/cancelamento"))
                .andExpect(status().isUnprocessableEntity());

        // o estoque não pode ser devolvido duas vezes
        assertThat(estoqueDe("Tucupi")).isEqualTo(antes);
    }

    @Disabled("Missão 1")
    @Test
    void missao1_cancelarPedidoInexistenteResponde404() throws Exception {
        api.perform(post("/api/pedidos/9999/cancelamento"))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- Missão 2

    @Disabled("Missão 2")
    @Test
    void missao2_pagamentoAprovadoMudaOPedidoParaPago() throws Exception {
        long pedido = criarPedido("Suco", 1);

        pagar(pedido, "chave-a-1", "PIX")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"))
                .andExpect(jsonPath("$.formaPagamento").value("PIX"));
    }

    @Disabled("Missão 2")
    @Test
    void missao2_mesmaChaveNaoCobraDuasVezes() throws Exception {
        long pedido = criarPedido("Suco", 1);
        int cobrancasAntes = gateway.totalDeCobrancas();

        pagar(pedido, "chave-b-1", "CARTAO").andExpect(status().isOk());
        // o cliente clicou duas vezes, ou a rede caiu e o aplicativo reenviou a mesma requisição
        pagar(pedido, "chave-b-1", "CARTAO")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGO"));

        assertThat(gateway.totalDeCobrancas()).isEqualTo(cobrancasAntes + 1);
    }

    @Disabled("Missão 2")
    @Test
    void missao2_pedidoJaPagoNaoAceitaOutroPagamento() throws Exception {
        long pedido = criarPedido("Suco", 1);
        pagar(pedido, "chave-c-1", "PIX").andExpect(status().isOk());

        pagar(pedido, "chave-c-2", "PIX")
                .andExpect(status().isUnprocessableEntity());
    }

    @Disabled("Missão 2")
    @Test
    void missao2_formaRecusadaPeloGatewayMantemOPedidoAguardando() throws Exception {
        long pedido = criarPedido("Suco", 1);

        pagar(pedido, "chave-d-1", "CHEQUE")
                .andExpect(status().isUnprocessableEntity());

        api.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/pedidos/" + pedido))
                .andExpect(jsonPath("$.status").value("AGUARDANDO_PAGAMENTO"));
    }

    @Disabled("Missão 2")
    @Test
    void missao2_semChaveDeIdempotenciaResponde400() throws Exception {
        long pedido = criarPedido("Suco", 1);

        api.perform(post("/api/pedidos/" + pedido + "/pagamento")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"forma\": \"PIX\"}"))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------- Missão 3
    // (depende da missão 2, porque o pedido precisa estar pago para entrar em preparo)

    @Disabled("Missão 3")
    @Test
    void missao3_entregaSegueAOrdemAteEntregue() throws Exception {
        long pedido = criarPedido("Goma", 1);
        pagar(pedido, "chave-e-1", "PIX").andExpect(status().isOk());

        mudarStatus(pedido, "EM_PREPARO").andExpect(status().isOk());
        mudarStatus(pedido, "EM_ROTA").andExpect(status().isOk());
        mudarStatus(pedido, "ENTREGUE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENTREGUE"));
    }

    @Disabled("Missão 3")
    @Test
    void missao3_naoPulaEtapa() throws Exception {
        long pedido = criarPedido("Goma", 1);
        pagar(pedido, "chave-f-1", "PIX").andExpect(status().isOk());

        mudarStatus(pedido, "ENTREGUE")
                .andExpect(status().isUnprocessableEntity());
    }

    @Disabled("Missão 3")
    @Test
    void missao3_pedidoNaoPagoNaoEntraEmPreparo() throws Exception {
        long pedido = criarPedido("Goma", 1);

        mudarStatus(pedido, "EM_PREPARO")
                .andExpect(status().isUnprocessableEntity());
    }

    @Disabled("Missão 3")
    @Test
    void missao3_statusQueNaoExisteResponde400() throws Exception {
        long pedido = criarPedido("Goma", 1);

        mudarStatus(pedido, "VOANDO")
                .andExpect(status().isBadRequest());
    }

    @Disabled("Missão 3")
    @Test
    void missao3_pedidoEmRotaNaoPodeSerCancelado() throws Exception {
        long pedido = criarPedido("Goma", 1);
        pagar(pedido, "chave-g-1", "PIX").andExpect(status().isOk());
        mudarStatus(pedido, "EM_PREPARO").andExpect(status().isOk());
        mudarStatus(pedido, "EM_ROTA").andExpect(status().isOk());

        api.perform(post("/api/pedidos/" + pedido + "/cancelamento"))
                .andExpect(status().isUnprocessableEntity());
    }
}
