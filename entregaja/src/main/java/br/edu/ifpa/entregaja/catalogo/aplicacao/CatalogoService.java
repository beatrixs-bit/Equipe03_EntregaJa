package br.edu.ifpa.entregaja.catalogo.aplicacao;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpa.entregaja.catalogo.dominio.Produto;
import br.edu.ifpa.entregaja.catalogo.persistencia.CategoriaRepository;
import br.edu.ifpa.entregaja.catalogo.persistencia.ProdutoRepository;
import br.edu.ifpa.entregaja.compartilhado.NaoEncontradoException;

@Service
public class CatalogoService implements CatalogoFachada {

    private final ProdutoRepository produtos;
    private final CategoriaRepository categorias;

    public CatalogoService(ProdutoRepository produtos, CategoriaRepository categorias) {
        this.produtos = produtos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    public List<ProdutoDTO> listar(String busca, Long categoriaId) {
        String termo = busca == null ? "" : busca.trim();
        List<Produto> encontrados = categoriaId == null
                ? produtos.findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNome(termo)
                : produtos.findByAtivoTrueAndCategoriaIdAndNomeContainingIgnoreCaseOrderByNome(categoriaId, termo);
        return encontrados.stream().map(ProdutoDTO::de).toList();
    }

    @Transactional(readOnly = true)
    public ProdutoDTO buscar(Long id) {
        return ProdutoDTO.de(produtoOuErro(id));
    }

    @Transactional(readOnly = true)
    public List<CategoriaDTO> listarCategorias() {
        return categorias.findAll().stream().map(c -> new CategoriaDTO(c.getId(), c.getNome())).toList();
    }

    @Override
    @Transactional
    public ProdutoResumo baixarEstoque(Long produtoId, int quantidade) {
        Produto produto = produtoOuErro(produtoId);
        produto.baixarEstoque(quantidade);
        return new ProdutoResumo(produto.getId(), produto.getNome(), produto.getPreco());
    }

    @Override
    @Transactional
    public void reporEstoque(Long produtoId, int quantidade) {
        produtoOuErro(produtoId).reporEstoque(quantidade);
    }

    private Produto produtoOuErro(Long id) {
        return produtos.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Produto " + id + " não existe."));
    }
}
