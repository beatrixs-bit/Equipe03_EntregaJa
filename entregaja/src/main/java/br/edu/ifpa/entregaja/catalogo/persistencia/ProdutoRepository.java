package br.edu.ifpa.entregaja.catalogo.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpa.entregaja.catalogo.dominio.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    List<Produto> findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNome(String nome);

    List<Produto> findByAtivoTrueAndCategoriaIdAndNomeContainingIgnoreCaseOrderByNome(Long categoriaId, String nome);
}
