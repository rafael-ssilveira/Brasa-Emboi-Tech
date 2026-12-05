package boi.embrasa.tech.backend.dto;
import jakarta.validation.Valid;
import boi.embrasa.tech.backend.entity.FormaPagamento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class VendaDTO {
    @NotNull(message = "A forma de pagamento é obrigatória.")
    private FormaPagamento formaPagamento;
    @NotEmpty(message = "A venda deve possuir pelo menos um item.")
    @Valid
    private List<ItemVendaDTO>itens;

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public List<ItemVendaDTO> getItens() {
        return itens;
    }

    public void setItens(List<ItemVendaDTO> itens) {
        this.itens = itens;
    }
}
