package boi.embrasa.tech.backend.repository;

import boi.embrasa.tech.backend.entity.ItemVenda;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemVendaRepository extends JpaRepository <ItemVenda, Integer> {
    List<ItemVenda> findByVenda_Id(Integer vendaId);
    boolean existsByProduto_Id(Integer produtoId);
}
