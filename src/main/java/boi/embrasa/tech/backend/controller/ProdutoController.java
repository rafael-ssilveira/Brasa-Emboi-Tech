package boi.embrasa.tech.backend.controller;
import boi.embrasa.tech.backend.service.ProdutoService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;
import java.util.List;
import boi.embrasa.tech.backend.dto.ProdutoDTO;
import boi.embrasa.tech.backend.dto.ProdutoRespostaDTO;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {
    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @PostMapping
    public ProdutoRespostaDTO salvar(@Valid @RequestBody ProdutoDTO dto) {
        return produtoService.salvar(dto);
    }

    @GetMapping
    public List<ProdutoRespostaDTO> listarTodos() {
        return produtoService.listarTodos();
    }

    @GetMapping("/{id:\\d+}")
    public ProdutoRespostaDTO buscarPorId(@PathVariable Integer id) {
        return produtoService.buscarPorId(id);
    }

    @DeleteMapping("/{id:\\d+}")
    public void excluir(@PathVariable Integer id) {
        produtoService.excluir(id);
    }

    @PutMapping("/{id:\\d+}")
    public ProdutoRespostaDTO atualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProdutoDTO dto) {
        return produtoService.atualizar(id, dto);
    }
    @GetMapping("/exportar")
    public ResponseEntity<List<ProdutoRespostaDTO>> exportarProdutos() {

        List<ProdutoRespostaDTO> produtos = produtoService.listarTodos();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=produtos.json"
                )
                .contentType(new MediaType(
                        "application",
                        "json",
                        StandardCharsets.UTF_8
                ))
                .body(produtos);
    }

}
