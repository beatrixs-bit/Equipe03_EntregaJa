package br.edu.ifpa.entregaja;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.edu.ifpa.entregaja.catalogo.dominio.Categoria;
import br.edu.ifpa.entregaja.catalogo.dominio.Produto;
import br.edu.ifpa.entregaja.catalogo.persistencia.CategoriaRepository;
import br.edu.ifpa.entregaja.catalogo.persistencia.ProdutoRepository;

/** Carrega o catálogo do marketplace toda vez que o sistema sobe. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final ProdutoRepository produtos;

    public DadosIniciais(CategoriaRepository categorias, ProdutoRepository produtos) {
        this.categorias = categorias;
        this.produtos = produtos;
    }

    @Override
    public void run(String... args) {
        Categoria mercearia = categorias.save(new Categoria("Mercearia"));
        Categoria lanches = categorias.save(new Categoria("Lanches"));
        Categoria bebidas = categorias.save(new Categoria("Bebidas"));
        Categoria farmacia = categorias.save(new Categoria("Farmácia"));

        produto("Farinha d'água 1 kg", "Farinha de Bragança, torrada", "18.00", 40, mercearia);
        produto("Tucupi 1 litro", "Tucupi amarelo temperado", "15.00", 25, mercearia);
        produto("Goma de tapioca 500 g", "Goma hidratada pronta para a frigideira", "9.50", 30, mercearia);
        produto("Castanha-do-pará 250 g", "Castanha sem casca", "24.90", 12, mercearia);
        produto("Arroz tipo 1 5 kg", "Arroz branco", "29.90", 20, mercearia);
        produto("Açaí médio 1 litro", "Açaí batido na hora", "28.00", 15, lanches);
        produto("Tapioca com queijo", "Tapioca recheada com queijo coalho", "12.00", 50, lanches);
        produto("Coxinha de frango", "Unidade", "7.00", 60, lanches);
        produto("Vatapá paraense", "Porção de 300 g", "22.00", 3, lanches);
        produto("Suco de cupuaçu 500 ml", "Polpa natural", "10.00", 35, bebidas);
        produto("Guaraná 2 litros", "Refrigerante", "9.00", 48, bebidas);
        produto("Água mineral 1,5 litro", "Sem gás", "4.50", 100, bebidas);
        produto("Dipirona 500 mg", "Cartela com 10 comprimidos", "6.90", 0, farmacia);
        produto("Protetor solar FPS 50", "Frasco de 120 ml", "39.90", 8, farmacia);
    }

    private void produto(String nome, String descricao, String preco, int estoque, Categoria categoria) {
        produtos.save(new Produto(nome, descricao, new BigDecimal(preco), estoque, categoria));
    }
}
