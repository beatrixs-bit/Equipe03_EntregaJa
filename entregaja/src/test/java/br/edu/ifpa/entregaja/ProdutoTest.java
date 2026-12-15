package br.edu.ifpa.entregaja;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import br.edu.ifpa.entregaja.catalogo.dominio.Categoria;
import br.edu.ifpa.entregaja.catalogo.dominio.Produto;
import br.edu.ifpa.entregaja.compartilhado.RegraDeNegocioException;

/**
 * Teste de unidade do dominio: não sobe o Spring nem o banco, por isso roda em milissegundos.
 * Usem este arquivo como modelo para testar as regras que vocês vao escrever em Pedido.
 */
class ProdutoTest {

    private Produto produtoComEstoque(int estoque) {
        return new Produto("Tapioca", "com queijo", new BigDecimal("12.00"), estoque, new Categoria("Lanches"));
    }

    @Test
    void baixaOEstoqueQuandoTemQuantidadeSuficiente() {
        Produto produto = produtoComEstoque(5);

        produto.baixarEstoque(2);

        assertThat(produto.getEstoque()).isEqualTo(3);
    }

    @Test
    void recusaVenderMaisDoQueTemEmEstoque() {
        Produto produto = produtoComEstoque(1);

        assertThatThrownBy(() -> produto.baixarEstoque(2))
                .isInstanceOf(RegraDeNegocioException.class);
        assertThat(produto.getEstoque()).isEqualTo(1);
    }

    @Test
    void recusaQuantidadeZeroOuNegativa() {
        Produto produto = produtoComEstoque(5);

        assertThatThrownBy(() -> produto.baixarEstoque(0))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}
