package br.edu.ifpa.entregaja.catalogo.aplicacao;

/**
 * Unica porta de entrada do modulo de catalogo para os outros modulos.
 *
 * O modulo de pedido NAO acessa ProdutoRepository nem a entidade Produto:
 * ele so conhece esta interface. E essa fronteira que permite, no Projeto Final,
 * tirar o catalogo (ou o pagamento) do monolito e transformar em um serviço separado
 * sem reescrever o modulo de pedido.
 */
public interface CatalogoFachada {

    /** Baixa o estoque do produto e devolve os dados necessarios para montar o item do pedido. */
    ProdutoResumo baixarEstoque(Long produtoId, int quantidade);

    /** Devolve ao estoque uma quantidade que tinha sido baixada (usado no cancelamento). */
    void reporEstoque(Long produtoId, int quantidade);
}
