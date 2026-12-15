package br.edu.ifpa.entregaja.catalogo.aplicacao;

import java.math.BigDecimal;

/** O que os outros modulos precisam saber de um produto. */
public record ProdutoResumo(Long id, String nome, BigDecimal preco) {
}
