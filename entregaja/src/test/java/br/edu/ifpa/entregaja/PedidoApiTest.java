package br.edu.ifpa.entregaja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** Testes do que já esta pronto: catalogo e fechamento de pedido. Todos devem passar desde o primeiro dia. */
class PedidoApiTest extends ApiBaseTest {

    @Test
    void listaOCatalogo() throws Exception {
        api.perform(get("/api/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(10))));
    }

    @Test
    void buscaProdutoPorParteDoNome() throws Exception {
        api.perform(get("/api/produtos").param("busca", "tapioca"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void produtoInexistenteResponde404() throws Exception {
        api.perform(get("/api/produtos/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void fechaPedidoEBaixaOEstoque() throws Exception {
        int antes = estoqueDe("Guaran");
        long produtoId = produto("Guaran").get("id").asLong();

        api.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content(corpoDoPedido(produtoId, 2)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("AGUARDANDO_PAGAMENTO"))
                .andExpect(jsonPath("$.total").value(18.00));

        assertThat(estoqueDe("Guaran")).isEqualTo(antes - 2);
    }

    @Test
    void pedidoSemItensResponde400() throws Exception {
        api.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteNome": "", "enderecoEntrega": "Rua A", "itens": []}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.clienteNome").exists())
                .andExpect(jsonPath("$.campos.itens").exists());
    }

    @Test
    void semEstoqueResponde422ENaoGravaNada() throws Exception {
        long comEstoque = produto("Arroz").get("id").asLong();
        long semEstoque = produto("Dipirona").get("id").asLong();
        int antes = estoqueDe("Arroz");

        api.perform(post("/api/pedidos").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"clienteNome": "Maria Souza", "enderecoEntrega": "Rua A",
                         "itens": [{"produtoId": %d, "quantidade": 1}, {"produtoId": %d, "quantidade": 1}]}
                        """.formatted(comEstoque, semEstoque)))
                .andExpect(status().isUnprocessableEntity());

        // o arroz tinha estoque, mas o pedido inteiro foi desfeito junto com a transação
        assertThat(estoqueDe("Arroz")).isEqualTo(antes);
    }
}
