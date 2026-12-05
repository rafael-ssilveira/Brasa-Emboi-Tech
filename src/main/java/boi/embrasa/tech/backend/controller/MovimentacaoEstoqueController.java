package boi.embrasa.tech.backend.controller;
import jakarta.validation.Valid;
import boi.embrasa.tech.backend.dto.MovimentacaoEstoqueDTO;
import boi.embrasa.tech.backend.entity.MovimentacaoEstoque;
import boi.embrasa.tech.backend.service.MovimentacaoEstoqueService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoEstoqueController {
    private final MovimentacaoEstoqueService movimentacaoEstoqueService;

    public MovimentacaoEstoqueController(MovimentacaoEstoqueService movimentacaoEstoqueService) {
        this.movimentacaoEstoqueService = movimentacaoEstoqueService;
    }

    @PostMapping
    public MovimentacaoEstoqueDTO registrar(@Valid @RequestBody MovimentacaoEstoque movimentacaoEstoque){
        return movimentacaoEstoqueService.registrar(movimentacaoEstoque);
    }
    @GetMapping
    public List<MovimentacaoEstoqueDTO> listarTodas(){
        return movimentacaoEstoqueService.listarTodas();
    }
    @GetMapping("/{id}")
    public MovimentacaoEstoqueDTO buscarPorId(@PathVariable Integer id){
        return movimentacaoEstoqueService.buscarPorId(id);
    }
}
