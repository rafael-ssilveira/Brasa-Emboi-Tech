package boi.embrasa.tech.backend.repository;

import boi.embrasa.tech.backend.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProdutoRepository extends JpaRepository <Produto, Integer> {
}
