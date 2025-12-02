package br.unisul.a3sdm.gestao_estoque_backend.repository;

import br.unisul.a3sdm.gestao_estoque_backend.model.Ferramenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FerramentaRepository extends JpaRepository<Ferramenta, Long> {

    List<Ferramenta> findByDisponivelTrue();

    List<Ferramenta> findByPrecoLessThan(Double preco);

    List<Ferramenta> findByMarcaContainingIgnoreCase(String marca);

    // Buscar ferramentas por categoria
    List<Ferramenta> findByCategoriaId(Long categoriaId);

    // Buscar ferramentas que não têm categoria
    List<Ferramenta> findByCategoriaIsNull();

    // NOVO: Buscar todas as ferramentas com categoria (usando JOIN FETCH)
    @Query("SELECT DISTINCT f FROM Ferramenta f LEFT JOIN FETCH f.categoria")
    List<Ferramenta> findAllWithCategoria();

    // NOVO: Buscar ferramenta por ID com categoria (usando JOIN FETCH)
    @Query("SELECT f FROM Ferramenta f LEFT JOIN FETCH f.categoria WHERE f.id = :id")
    Optional<Ferramenta> findByIdWithCategoria(@Param("id") Long id);

    // NOVO: Buscar ferramentas disponíveis com categoria
    @Query("SELECT f FROM Ferramenta f LEFT JOIN FETCH f.categoria WHERE f.disponivel = true")
    List<Ferramenta> findDisponiveisWithCategoria();

    // NOVO: Buscar ferramentas por marca com categoria
    @Query("SELECT f FROM Ferramenta f LEFT JOIN FETCH f.categoria WHERE LOWER(f.marca) LIKE LOWER(CONCAT('%', :marca, '%'))")
    List<Ferramenta> findByMarcaWithCategoria(@Param("marca") String marca);

    // NOVO: Relatório quantidade por categoria
    @Query("SELECT c.nome, COUNT(f) FROM Ferramenta f LEFT JOIN f.categoria c GROUP BY c.nome")
    List<Object[]> findQuantidadeProdutosPorCategoria();
}