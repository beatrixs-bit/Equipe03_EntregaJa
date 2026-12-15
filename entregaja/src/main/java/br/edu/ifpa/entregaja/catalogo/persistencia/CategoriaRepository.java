package br.edu.ifpa.entregaja.catalogo.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import br.edu.ifpa.entregaja.catalogo.dominio.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
