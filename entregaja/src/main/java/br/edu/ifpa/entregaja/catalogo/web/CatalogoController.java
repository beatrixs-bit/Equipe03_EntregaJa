package br.edu.ifpa.entregaja.catalogo.web;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpa.entregaja.catalogo.aplicacao.CatalogoService;
import br.edu.ifpa.entregaja.catalogo.aplicacao.CategoriaDTO;
import br.edu.ifpa.entregaja.catalogo.aplicacao.ProdutoDTO;

/** Camada de apresentacao: so recebe a requisição, chama o serviço e devolve a resposta. */
@RestController
@RequestMapping("/api")
public class CatalogoController {

    private final CatalogoService catalogo;

    public CatalogoController(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/produtos")
    public List<ProdutoDTO> listar(@RequestParam(required = false) String busca,
            @RequestParam(required = false) Long categoriaId) {
        return catalogo.listar(busca, categoriaId);
    }

    @GetMapping("/produtos/{id}")
    public ProdutoDTO buscar(@PathVariable Long id) {
        return catalogo.buscar(id);
    }

    @GetMapping("/categorias")
    public List<CategoriaDTO> categorias() {
        return catalogo.listarCategorias();
    }
}
