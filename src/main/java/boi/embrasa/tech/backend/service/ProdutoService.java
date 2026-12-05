package boi.embrasa.tech.backend.service;
import boi.embrasa.tech.backend.repository.ItemVendaRepository;
import boi.embrasa.tech.backend.repository.MovimentacaoEstoqueRepository;
import org.springframework.stereotype.Service;
import boi.embrasa.tech.backend.entity.Produto;
import boi.embrasa.tech.backend.repository.ProdutoRepository;
import boi.embrasa.tech.backend.dto.ProdutoRespostaDTO;
import boi.embrasa.tech.backend.dto.ProdutoDTO;
import java.util.List;
@Service
public class ProdutoService {
    private final ProdutoRepository produtoRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    public ProdutoService(ProdutoRepository produtoRepository, ItemVendaRepository itemVendaRepository, MovimentacaoEstoqueRepository movimentacaoEstoqueRepository) {
        this.produtoRepository = produtoRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
    }

    private ProdutoRespostaDTO converterParaDTO(Produto produto) {

        ProdutoRespostaDTO dto = new ProdutoRespostaDTO();

        dto.setId(produto.getId());
        dto.setNomeProduto(produto.getNomeProduto());
        dto.setPrecoProduto(produto.getPrecoProduto());
        dto.setQtdEstoque(produto.getQtdEstoque());
        dto.setDescricao(produto.getDescricao());
        dto.setUnidadeMedida(produto.getUnidadeMedida());

        return dto;
    }

    private Produto converterParaEntidade(ProdutoDTO dto) {
        Produto produto = new Produto();

        produto.setNomeProduto(dto.getNomeProduto());
        produto.setPrecoProduto(dto.getPrecoProduto());
        produto.setQtdEstoque(dto.getQtdEstoque());
        produto.setDescricao(dto.getDescricao());
        produto.setUnidadeMedida(dto.getUnidadeMedida());

        return produto;
    }

    public ProdutoRespostaDTO salvar(ProdutoDTO dto) {
        Produto produto = converterParaEntidade(dto);

        Produto produtoSalvo = produtoRepository.save(produto);

        return converterParaDTO(produtoSalvo);
    }

    public List<ProdutoRespostaDTO> listarTodos() {
        return produtoRepository.findAll()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    public ProdutoRespostaDTO buscarPorId(Integer id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

        return converterParaDTO(produto);
    }

    private Produto buscarEntidadePorId(Integer id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
    }

    public void excluir(Integer id) {

        Produto produto = buscarEntidadePorId(id);

        boolean possuiVendas = itemVendaRepository.existsByProduto_Id(id);

        boolean possuiMovimentacoes = movimentacaoEstoqueRepository.existsByProduto_Id(id);

        if (possuiVendas || possuiMovimentacoes) {
            throw new RuntimeException(
                    "Não é possível excluir este produto porque existem registros associados a ele."
            );
        }

        produtoRepository.delete(produto);
    }
    public ProdutoRespostaDTO atualizar(Integer id, ProdutoDTO dto) {

        Produto produto = buscarEntidadePorId(id);

        produto.setNomeProduto(dto.getNomeProduto());
        produto.setPrecoProduto(dto.getPrecoProduto());
        produto.setQtdEstoque(dto.getQtdEstoque());
        produto.setDescricao(dto.getDescricao());
        produto.setUnidadeMedida(dto.getUnidadeMedida());

        Produto produtoAtualizado = produtoRepository.save(produto);

        return converterParaDTO(produtoAtualizado);
    }
}
