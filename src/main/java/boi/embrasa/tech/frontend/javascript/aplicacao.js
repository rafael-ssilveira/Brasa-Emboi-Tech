import { buscarProdutos, cadastrarProduto, atualizarProduto, excluirProduto, registrarMovimentacao, buscarMovimentacoes, registrarVenda, buscarVendas, exportarProdutos, exportarVendas } from "./api.js";
let produtosDisponiveis = [];
let itensVenda = [];
const opcoesMenu = document.querySelectorAll(".navegacao a");
const telas = document.querySelectorAll(".tela");
opcoesMenu.forEach(opcao => {

    opcao.addEventListener("click", (evento) => {

        evento.preventDefault();

        const telaDestino = opcao.dataset.tela;
        
        telas.forEach(tela => {
            tela.classList.remove("ativa");
        });

        opcoesMenu.forEach(item => {
            item.classList.remove("ativo");
        });

        document.getElementById(telaDestino).classList.add("ativa");

        opcao.classList.add("ativo");

        if (telaDestino === "inicio") {
        carregarPainelInicial();
}
        if (telaDestino === "produtos") {
        carregarProdutos();
}
        if (telaDestino === "estoque") {
    carregarProdutosMovimentacao();
    carregarEstoque();
}

if (telaDestino === "vendas") {
    carregarProdutosVenda();
    carregarVendas();
}
    });

});

async function carregarProdutos() {

    const listaProdutos = document.getElementById("lista-produtos");

    listaProdutos.textContent = "Carregando produtos...";

    try {

        const produtos = await buscarProdutos();

        listaProdutos.innerHTML = "";

        if (produtos.length === 0) {
            listaProdutos.textContent = "Nenhum produto cadastrado.";
            return;
        }

        produtos.forEach(produto => {

            const cartao = document.createElement("div");

            cartao.classList.add("cartao-produto");

cartao.innerHTML = `
    <h3>${produto.nomeProduto}</h3>

    <p>Preço: R$ ${Number(produto.precoProduto).toFixed(2)}</p>

    <p>Estoque: ${produto.qtdEstoque} ${produto.unidadeMedida}</p>

    <button class="botao-editar" data-id="${produto.id}">
        Editar
    </button>
    <button class="botao-excluir" data-id="${produto.id}">
    Excluir
</button>
`;
            listaProdutos.appendChild(cartao);
        });

    } catch (erro) {

        console.error(erro);

        listaProdutos.textContent =
            "Não foi possível carregar os produtos.";
    }
}

const formularioProduto = document.getElementById("form-cadastro-produto");

formularioProduto.addEventListener("submit", async (evento) => {

    evento.preventDefault();

    const produto = {
        nomeProduto: document.getElementById("nomeProduto").value.trim(),
        descricao: document.getElementById("descricao").value.trim(),
        precoProduto: Number(document.getElementById("precoProduto").value),
        qtdEstoque: Number(document.getElementById("qtdEstoque").value),
        unidadeMedida: document.getElementById("unidadeMedida").value
    };

    try {

        await cadastrarProduto(produto);

        alert("Produto cadastrado com sucesso!");

        formularioProduto.reset();

        await carregarProdutos();

    } catch (erro) {

        console.error(erro);

        alert("Não foi possível cadastrar o produto.");

    }

});


const listaProdutos = document.getElementById("lista-produtos");
const areaEdicao = document.getElementById("area-edicao");

listaProdutos.addEventListener("click", async (evento) => {

    const botao = evento.target.closest(".botao-editar");

    if (!botao) {
        return;
    }

    const id = Number(botao.dataset.id);

    try {
        const produtos = await buscarProdutos();

        const produto = produtos.find(item => item.id === id);

        if (!produto) {
            throw new Error("Produto não encontrado.");
        }

        document.getElementById("id-edicao").value = produto.id;
        document.getElementById("nome-edicao").value = produto.nomeProduto;
        document.getElementById("descricao-edicao").value = produto.descricao ?? "";
        document.getElementById("preco-edicao").value = produto.precoProduto;
        document.getElementById("estoque-edicao").value = produto.qtdEstoque;
        document.getElementById("unidade-edicao").value = produto.unidadeMedida;

        areaEdicao.hidden = false;

        areaEdicao.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });

    } catch (erro) {
        console.error(erro);
        alert("Não foi possível carregar os dados do produto.");
    }
});
const formularioEdicao = document.getElementById("form-edicao-produto");

formularioEdicao.addEventListener("submit", async (evento) => {

    evento.preventDefault();

    const id = Number(document.getElementById("id-edicao").value);

    const produtoAtualizado = {
        nomeProduto: document.getElementById("nome-edicao").value,
        descricao: document.getElementById("descricao-edicao").value,
        precoProduto: Number(document.getElementById("preco-edicao").value),
        qtdEstoque: Number(document.getElementById("estoque-edicao").value),
        unidadeMedida: document.getElementById("unidade-edicao").value
    };

    try {
        await atualizarProduto(id, produtoAtualizado);

        alert("Produto atualizado com sucesso!");

        areaEdicao.hidden = true;
        formularioEdicao.reset();

        await carregarProdutos();

    } catch (erro) {
        console.error(erro);
        alert("Não foi possível atualizar o produto.");
    }
});
document.getElementById("cancelar-edicao").addEventListener("click", () => {
    areaEdicao.hidden = true;
    formularioEdicao.reset();
});
listaProdutos.addEventListener("click", async (evento) => {

    const botao = evento.target.closest(".botao-excluir");

    if (!botao) {
        return;
    }

    const id = Number(botao.dataset.id);

    const confirmacao = confirm("Tem certeza de que deseja excluir este produto?");

    if (!confirmacao) {
        return;
    }

    try {
        await excluirProduto(id);

        alert("Produto excluído com sucesso!");

        await carregarProdutos();

    } catch (erro) {
        console.error(erro);
        alert("Não foi possível excluir o produto.");
    }
});
async function carregarProdutosMovimentacao() {

    const campoProduto = document.getElementById("produto-movimentacao");

    try {

        const produtos = await buscarProdutos();

        campoProduto.innerHTML = `
            <option value="">Selecione um produto</option>
        `;

        produtos.forEach(produto => {

            const opcao = document.createElement("option");

            opcao.value = produto.id;

            opcao.textContent = `${produto.nomeProduto} - Estoque: ${produto.qtdEstoque} ${produto.unidadeMedida}`;

            campoProduto.appendChild(opcao);

        });

    } catch (erro) {

        console.error(erro);

        campoProduto.innerHTML = `
            <option value="">Erro ao carregar produtos</option>
        `;

    }
}
async function carregarEstoque() {

    const listaEstoque = document.getElementById("lista-estoque");

    listaEstoque.textContent = "Carregando estoque...";

    try {

        const produtos = await buscarProdutos();

        listaEstoque.innerHTML = "";

        if (produtos.length === 0) {
            listaEstoque.textContent = "Nenhum produto cadastrado.";
            return;
        }

        produtos.forEach(produto => {

            const cartao = document.createElement("div");

            cartao.classList.add("cartao-produto");

            cartao.innerHTML = `
                <h3>${produto.nomeProduto}</h3>

                <p>
                    Quantidade disponível:
                    <strong>${produto.qtdEstoque} ${produto.unidadeMedida}</strong>
                </p>
            `;

            listaEstoque.appendChild(cartao);

        });

    } catch (erro) {

        console.error(erro);

        listaEstoque.textContent = "Não foi possível carregar o estoque.";

    }
}
const formularioMovimentacao = document.getElementById("form-movimentacao");

formularioMovimentacao.addEventListener("submit", async (evento) => {

    evento.preventDefault();

    const movimentacao = {
        produto: {
            id: Number(document.getElementById("produto-movimentacao").value)
        },
        tipoMovimentacao: document.getElementById("tipo-movimentacao").value,
        quantidade: Number(document.getElementById("quantidade-movimentacao").value)
    };

    try {

        await registrarMovimentacao(movimentacao);

        alert("Movimentação registrada com sucesso!");

        formularioMovimentacao.reset();

        await carregarProdutosMovimentacao();
        await carregarEstoque();
        await carregarMovimentacoes();

    } catch (erro) {

        console.error(erro);

        alert("Não foi possível registrar a movimentação. Verifique os dados e o estoque disponível.");

    }
});
async function carregarMovimentacoes() {

    const listaMovimentacoes = document.getElementById("lista-movimentacoes");

    listaMovimentacoes.textContent = "Carregando movimentações...";

    try {

        const movimentacoes = await buscarMovimentacoes();

        listaMovimentacoes.innerHTML = "";

        if (movimentacoes.length === 0) {
            listaMovimentacoes.textContent = "Nenhuma movimentação registrada.";
            return;
        }

        movimentacoes.forEach(movimentacao => {

            const cartao = document.createElement("div");

            cartao.classList.add("cartao-produto");

            const data = new Date(movimentacao.dataHora).toLocaleString("pt-BR");

            cartao.innerHTML = `
                <h3>${movimentacao.nomeProduto}</h3>

                <p>Tipo: ${movimentacao.tipoMovimentacao}</p>

                <p>Quantidade: ${movimentacao.quantidade}</p>

                <p>Data: ${data}</p>
            `;

            listaMovimentacoes.appendChild(cartao);

        });

    } catch (erro) {

        console.error(erro);

        listaMovimentacoes.textContent = "Não foi possível carregar o histórico.";

    }
}
async function carregarProdutosVenda() {

    const campoProduto = document.getElementById("produto-venda");

    try {

        produtosDisponiveis = await buscarProdutos();

        campoProduto.innerHTML = `
            <option value="">Selecione um produto</option>
        `;

        produtosDisponiveis.forEach(produto => {

            const opcao = document.createElement("option");

            opcao.value = produto.id;

            opcao.textContent =
                `${produto.nomeProduto} - R$ ${Number(produto.precoProduto).toFixed(2)} - Estoque: ${produto.qtdEstoque} ${produto.unidadeMedida}`;

            campoProduto.appendChild(opcao);

        });

    } catch (erro) {

        console.error(erro);

        campoProduto.innerHTML = `
            <option value="">Erro ao carregar produtos</option>
        `;

    }
}
document.getElementById("adicionar-item").addEventListener("click", () => {

    const produtoId = Number(document.getElementById("produto-venda").value);

    const quantidade = Number(document.getElementById("quantidade-venda").value);

    if (!produtoId || quantidade <= 0) {
        alert("Selecione um produto e informe uma quantidade válida.");
        return;
    }

    const produto = produtosDisponiveis.find(item => item.id === produtoId);

    if (!produto) {
        alert("Produto não encontrado.");
        return;
    }

    const precoUnitario = Number(produto.precoProduto);

    const subtotal = quantidade * precoUnitario;

    const item = {
        produtoId: produto.id,
        nomeProduto: produto.nomeProduto,
        quantidade: quantidade,
        precoUnitario: precoUnitario,
        subtotal: subtotal
    };

    itensVenda.push(item);

    exibirItensVenda();

    document.getElementById("produto-venda").value = "";
    document.getElementById("quantidade-venda").value = "";

});
function exibirItensVenda() {

    const listaItens = document.getElementById("itens-venda");

    const campoTotal = document.getElementById("total-venda");

    listaItens.innerHTML = "";

    let total = 0;

    if (itensVenda.length === 0) {
        listaItens.textContent = "Nenhum produto adicionado.";
    }

    itensVenda.forEach((item, indice) => {

        const cartao = document.createElement("div");

        cartao.classList.add("cartao-produto");

        cartao.innerHTML = `
            <h3>${item.nomeProduto}</h3>

            <p>Quantidade: ${item.quantidade}</p>

            <p>Preço unitário: R$ ${item.precoUnitario.toFixed(2)}</p>

            <p>Subtotal: R$ ${item.subtotal.toFixed(2)}</p>

            <button
                type="button"
                class="botao-excluir"
                data-indice="${indice}">
                Remover
            </button>
        `;

        listaItens.appendChild(cartao);

        total += item.subtotal;

    });

    campoTotal.textContent = total.toFixed(2).replace(".", ",");
}
document.getElementById("itens-venda").addEventListener("click", (evento) => {

    const botao = evento.target.closest(".botao-excluir");

    if (!botao) {
        return;
    }

    const indice = Number(botao.dataset.indice);

    itensVenda.splice(indice, 1);

    exibirItensVenda();

});
document.getElementById("form-venda").addEventListener("submit", async (evento) => {

    evento.preventDefault();

    if (itensVenda.length === 0) {
        alert("Adicione pelo menos um produto à venda.");
        return;
    }

    const venda = {
        formaPagamento: document.getElementById("forma-pagamento").value,

        itens: itensVenda.map(item => ({
            produtoId: item.produtoId,
            quantidade: item.quantidade
        }))
    };

    try {

        const vendaRegistrada = await registrarVenda(venda);
        await carregarVendas();

        alert(
            `Venda registrada com sucesso!\nTotal: R$ ${Number(vendaRegistrada.valorTotal).toFixed(2).replace(".", ",")}`
        );

        itensVenda = [];

        exibirItensVenda();

        evento.target.reset();

        await carregarProdutosVenda();

    } catch (erro) {

        console.error(erro);

        alert("Não foi possível registrar a venda. Verifique o estoque disponível.");

    }

});
async function carregarVendas() {

    const listaVendas = document.getElementById("lista-vendas");

    listaVendas.textContent = "Carregando vendas...";

    try {

        const vendas = await buscarVendas();

        listaVendas.innerHTML = "";

        if (vendas.length === 0) {
            listaVendas.textContent = "Nenhuma venda registrada.";
            return;
        }

        vendas.forEach(venda => {

            const cartao = document.createElement("div");

            cartao.classList.add("cartao-produto");

            const data = new Date(venda.dataHora).toLocaleString("pt-BR");

            const itens = venda.itens.map(item => `
                <p>
                    ${item.nomeProduto} -
                    ${item.quantidade} -
                    R$ ${Number(item.subtotal).toFixed(2).replace(".", ",")}
                </p>
            `).join("");

            cartao.innerHTML = `
                <h3>Venda #${venda.id}</h3>

                <p>Data: ${data}</p>

                <p>Pagamento: ${venda.formaPagamento}</p>

                <h4>Produtos:</h4>

                ${itens}

                <h3>
                    Total: R$ ${Number(venda.valorTotal).toFixed(2).replace(".", ",")}
                </h3>
            `;

            listaVendas.appendChild(cartao);

        });

    } catch (erro) {

        console.error(erro);

        listaVendas.textContent = "Não foi possível carregar o histórico de vendas.";

    }
}
document.getElementById("exportar-produtos")
    .addEventListener("click", () => {
        exportarProdutos();
    });

document.getElementById("exportar-vendas")
    .addEventListener("click", () => {
        exportarVendas();
    });