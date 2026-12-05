package boi.embrasa.tech.backend.dto;

import boi.embrasa.tech.backend.entity.FormaPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VendaRespostaDTO {

    private Integer id;
    private LocalDateTime dataHora;
    private FormaPagamento formaPagamento;
    private BigDecimal valorTotal;
    private List<ItemVendaRespostaDTO> itens;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(BigDecimal valorTotal) {
        this.valorTotal = valorTotal;
    }

    public List<ItemVendaRespostaDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaRespostaDTO> itens) {
        this.itens = itens;
    }
}