package boi.embrasa.tech.backend.service;

import boi.embrasa.tech.backend.dto.VendaDTO;
import boi.embrasa.tech.backend.entity.*;
import boi.embrasa.tech.backend.repository.ItemVendaRepository;
import boi.embrasa.tech.backend.repository.MovimentacaoEstoqueRepository;
import boi.embrasa.tech.backend.repository.ProdutoRepository;
import boi.embrasa.tech.backend.repository.VendaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import boi.embrasa.tech.backend.dto.VendaRespostaDTO;
import boi.embrasa.tech.backend.dto.ItemVendaRespostaDTO;
import java.util.List;

@Service
public class VendaService {
    private final VendaRepository vendaRepository;
    private final ItemVendaRepository itemVendaRepository;
    private final ProdutoRepository produtoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private BigDecimal calcularSubtotal(BigDecimal quantidade, BigDecimal precoUnitario) {
        return quantidade.multiply(precoUnitario);
    }
    public VendaService(VendaRepository vendaRepository, ItemVendaRepository itemVendaRepository, ProdutoRepository produtoRepository, MovimentacaoEstoqueRepository movimentacaoEstoqueRepository) {
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
        this.produtoRepository = produtoRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
    }
    public List<VendaRespostaDTO> listarTodas(){
        return vendaRepository.findAll().stream().map(this::converterParaDTO).toList();
    }

    public VendaRespostaDTO buscarPorId(Integer id) {
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venda não encontrada"));

        return converterParaDTO(venda);
    }

    private void validarVenda(VendaDTO dto) {

        if (dto == null) {
            throw new RuntimeException("Dados da venda não informados");
        }

        if (dto.getFormaPagamento() == null) {
            throw new RuntimeException("Informe a forma de pagamento");
        }

        if (dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new RuntimeException("A venda precisa ter pelo menos um item");
        }

        for (var item : dto.getItens()) {

            if (item.getProdutoId() == null) {
                throw new RuntimeException("Informe o produto");
            }

            if (item.getQuantidade() == null ||
                    item.getQuantidade().signum() <= 0) {
                throw new RuntimeException("A quantidade deve ser maior que zero");
            }

            if (!produtoRepository.existsById(item.getProdutoId())) {
                throw new RuntimeException(
                        "Produto não encontrado: " + item.getProdutoId()
                );
            }
        }
    }
    @Transactional
    public VendaRespostaDTO registrarVenda(VendaDTO dto) {

        validarVenda(dto);

        Venda venda = new Venda();

        venda.setDataHora(LocalDateTime.now());
        venda.setFormaPagamento(dto.getFormaPagamento());
        venda.setValorTotal(BigDecimal.ZERO);

        venda = vendaRepository.save(venda);

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (var itemDTO : dto.getItens()) {

            Produto produto = produtoRepository
                    .findById(itemDTO.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado"));

            validarEstoque(produto, itemDTO.getQuantidade());

            BigDecimal precoUnitario = produto.getPrecoProduto();

            BigDecimal subtotal = calcularSubtotal(
                    itemDTO.getQuantidade(),
                    precoUnitario
            );

            ItemVenda itemVenda = new ItemVenda();

            itemVenda.setVenda(venda);
            itemVenda.setProduto(produto);
            itemVenda.setQuantidade(itemDTO.getQuantidade());
            itemVenda.setPrecoUnitario(precoUnitario);
            itemVenda.setSubtotal(subtotal);

            itemVendaRepository.save(itemVenda);

            produto.setQtdEstoque(
                    produto.getQtdEstoque().subtract(itemDTO.getQuantidade())
            );

            produtoRepository.save(produto);

            MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();

            movimentacao.setProduto(produto);
            movimentacao.setTipoMovimentacao(TipoMovimentacao.SAIDA);
            movimentacao.setQuantidade(itemDTO.getQuantidade());
            movimentacao.setDataHora(LocalDateTime.now());

            movimentacaoEstoqueRepository.save(movimentacao);

            valorTotal = valorTotal.add(subtotal);
        }

        venda.setValorTotal(valorTotal);
        venda = vendaRepository.save(venda);

        return converterParaDTO(venda);
    }
    private void validarEstoque(Produto produto, BigDecimal quantidade) {

        if (produto.getQtdEstoque().compareTo(quantidade) < 0) {
            throw new RuntimeException(
                    "Estoque insuficiente para o produto: "
                            + produto.getNomeProduto()
            );
        }
    }
    private ItemVendaRespostaDTO converterItemParaDTO(ItemVenda item) {

        ItemVendaRespostaDTO dto = new ItemVendaRespostaDTO();

        dto.setProdutoId(item.getProduto().getId());
        dto.setNomeProduto(item.getProduto().getNomeProduto());
        dto.setQuantidade(item.getQuantidade());
        dto.setPrecoUnitario(item.getPrecoUnitario());
        dto.setSubtotal(item.getSubtotal());

        return dto;
    }

    private VendaRespostaDTO converterParaDTO(Venda venda) {
        VendaRespostaDTO dto = new VendaRespostaDTO();

        dto.setId(venda.getId());
        dto.setDataHora(venda.getDataHora());
        dto.setFormaPagamento(venda.getFormaPagamento());
        dto.setValorTotal(venda.getValorTotal());

        List<ItemVendaRespostaDTO> itensDTO = itemVendaRepository
                .findByVenda_Id(venda.getId())
                .stream()
                .map(this::converterItemParaDTO)
                .toList();

        dto.setItens(itensDTO);

        return dto;
    }

}
