package br.edu.ifpa.entregaja.catalogo.aplicacao;

import java.math.BigDecimal;

import br.edu.ifpa.entregaja.catalogo.dominio.Produto;

/** O que a API devolve sobre um produto. A entidade Produto nunca sai da camada de serviço. */
public record ProdutoDTO(Long id, String nome, String descricao, BigDecimal preco, int estoque,
        Long categoriaId, String categoria) {

    public static ProdutoDTO de(Produto p) {
        return new ProdutoDTO(p.getId(), p.getNome(), p.getDescricao(), p.getPreco(), p.getEstoque(),
                p.getCategoria().getId(), p.getCategoria().getNome());
    }
}
