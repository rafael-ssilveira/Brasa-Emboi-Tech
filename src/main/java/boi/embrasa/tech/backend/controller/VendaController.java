package boi.embrasa.tech.backend.controller;
import jakarta.validation.Valid;
import boi.embrasa.tech.backend.dto.VendaDTO;
import boi.embrasa.tech.backend.dto.VendaRespostaDTO;
import boi.embrasa.tech.backend.service.VendaService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;
@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    public VendaRespostaDTO registrarVenda(@Valid @RequestBody VendaDTO dto) {
        return vendaService.registrarVenda(dto);
    }

    @GetMapping
    public List<VendaRespostaDTO> listarTodas() {
        return vendaService.listarTodas();
    }

    @GetMapping("/{id:\\d+}")
    public VendaRespostaDTO buscarPorId(@PathVariable Integer id) {
        return vendaService.buscarPorId(id);
    }
    @GetMapping("/exportar")
    public ResponseEntity<List<VendaRespostaDTO>> exportarVendas() {

        List<VendaRespostaDTO> vendas = vendaService.listarTodas();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=vendas.json"
                )
                .contentType(new MediaType(
                        "application",
                        "json",
                        StandardCharsets.UTF_8
                ))
                .body(vendas);
    }
}
