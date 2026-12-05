package boi.embrasa.tech.backend.service;

import boi.embrasa.tech.backend.dto.MovimentacaoEstoqueDTO;
import boi.embrasa.tech.backend.entity.MovimentacaoEstoque;
import boi.embrasa.tech.backend.entity.Produto;
import boi.embrasa.tech.backend.entity.TipoMovimentacao;
import boi.embrasa.tech.backend.repository.MovimentacaoEstoqueRepository;
import boi.embrasa.tech.backend.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimentacaoEstoqueService {
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final ProdutoRepository produtoRepository;

    public MovimentacaoEstoqueService(MovimentacaoEstoqueRepository movimentacaoEstoqueRepository, ProdutoRepository produtoRepository) {
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.produtoRepository = produtoRepository;
    }
    private MovimentacaoEstoqueDTO converterParaDTO(
            MovimentacaoEstoque movimentacao) {
        MovimentacaoEstoqueDTO dto = new MovimentacaoEstoqueDTO();
        dto.setId(movimentacao.getId());
        dto.setProdutoId(movimentacao.getProduto().getId());
        dto.setNomeProduto(movimentacao.getProduto().getNomeProduto());
        dto.setTipoMovimentacao(movimentacao.getTipoMovimentacao());
        dto.setQuantidade(movimentacao.getQuantidade());
        dto.setDataHora(movimentacao.getDataHora());
        return dto;
    }

    @Transactional
    public MovimentacaoEstoqueDTO registrar(MovimentacaoEstoque movimentacao){
        if (movimentacao.getQuantidade() == null || movimentacao.getQuantidade().compareTo(BigDecimal.ZERO) <=0){
            throw new IllegalArgumentException("A quantidade deve ser maior que zero");
        }
        if (movimentacao.getProduto() == null ||
                movimentacao.getProduto().getId() == null) {
            throw new IllegalArgumentException(
                    "É necessário informar um produto válido"
            );
        }
        if (movimentacao.getTipoMovimentacao() == null) {
            throw new IllegalArgumentException(
                    "É necessário informar o tipo de movimentação"
            );

        }
        Integer produtoId = movimentacao.getProduto().getId();
        Produto produto = produtoRepository.findById(produtoId).orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        movimentacao.setProduto(produto);
        BigDecimal estoqueAtual = produto.getQtdEstoque();
        BigDecimal quantidade = movimentacao.getQuantidade();

        if(movimentacao.getTipoMovimentacao() == TipoMovimentacao.ENTRADA){
            produto.setQtdEstoque(estoqueAtual.add(quantidade));
        }else if(movimentacao.getTipoMovimentacao() == TipoMovimentacao.SAIDA){
            if(estoqueAtual.compareTo(quantidade) <0){
                throw new IllegalArgumentException("Estoque insuficiente");
            }
            produto.setQtdEstoque(estoqueAtual.subtract(quantidade));
        }else {
            throw new IllegalArgumentException("Tipo de movimentação inválida");
        }
        movimentacao.setDataHora(LocalDateTime.now());
        produtoRepository.save(produto);
        MovimentacaoEstoque salva = movimentacaoEstoqueRepository.save(movimentacao);
        return converterParaDTO(salva);
    }
    public List<MovimentacaoEstoqueDTO> listarTodas() {
        return movimentacaoEstoqueRepository.findAll().stream().map(this::converterParaDTO).toList();
    }

    public MovimentacaoEstoqueDTO buscarPorId(Integer id) {
        MovimentacaoEstoque movimentacaoEstoque = movimentacaoEstoqueRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Movimentação não encontrada.")
                );
        return converterParaDTO(movimentacaoEstoque);
    }
}
