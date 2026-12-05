package boi.embrasa.tech.backend.repository;

import boi.embrasa.tech.backend.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEstoqueRepository extends JpaRepository <MovimentacaoEstoque, Integer> {
    boolean existsByProduto_Id(Integer produtoId);
}
