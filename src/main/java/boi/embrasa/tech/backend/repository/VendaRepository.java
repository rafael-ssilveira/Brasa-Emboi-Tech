package boi.embrasa.tech.backend.repository;

import boi.embrasa.tech.backend.entity.Venda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendaRepository extends JpaRepository <Venda, Integer> {
}
